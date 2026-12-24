const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProgress(uid, now) {
  return {
    userId: uid,
    playerAlias: "Jugador #482193",
    classicHighScore: 4200,
    unlockedLevel: 12,
    totalStars: 30,
    totalLinesCleared: 48,
    maxComboStreak: 4,
    gamesPlayed: 9,
    difficulty: "NORMAL",
    createdAt: now,
    updatedAt: now,
  };
}

function validLeaderboardEntry(uid, now, visibility = "PUBLIC") {
  return {
    userId: uid,
    playerAlias: "Jugador #482193",
    classicHighScore: 4200,
    unlockedLevel: 12,
    totalStars: 30,
    maxComboStreak: 4,
    totalLinesCleared: 48,
    difficulty: "NORMAL",
    visibility,
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied on all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserProgress(ALICE_UID, now)));
  await assertFails(unauthDb.collection("leaderboard").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("leaderboard").doc(ALICE_UID).set(validLeaderboardEntry(ALICE_UID, now)));
});

test("User progress: owner create, partial update, cross-user denied, ghost field denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProgress(ALICE_UID, created))
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update preserving createdAt & userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      classicHighScore: 5500,
      unlockedLevel: 15,
      updatedAt: updated,
    })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ classicHighScore: 999999, updatedAt: updated })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ createdAt: updated, updatedAt: updated })
  );

  // Reject ghost field / @DocumentId 'id' / PII fields
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...validUserProgress(BOB_UID, created),
      id: BOB_UID,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...validUserProgress(BOB_UID, created),
      ipAddress: "127.0.0.1",
    })
  );
});

test("Level records subcollection: owner CRUD works, cross-user and bounds denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelRecords").doc("1").set({
      levelId: 1,
      bestScore: 350,
      stars: 3,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelRecords").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelRecords").doc("1").update({
      bestScore: 420,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("levelRecords").get()
  );

  // Out-of-range levelId / stars denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelRecords").doc("999").set({
      levelId: 999,
      bestScore: 100,
      stars: 2,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelRecords").doc("2").set({
      levelId: 2,
      bestScore: 100,
      stars: 5,
      updatedAt: now,
    })
  );
});

test("Leaderboard: public query succeeds, unfiltered query fails, private hidden, owner-only write", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const future = new Date(Date.now() + 60000);

  // Alice writes PUBLIC record, Bob writes PRIVATE record
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(validLeaderboardEntry(ALICE_UID, created, "PUBLIC"))
  );
  await assertSucceeds(
    bobDb.collection("leaderboard").doc(BOB_UID).set(validLeaderboardEntry(BOB_UID, created, "PRIVATE"))
  );

  // Filtered PUBLIC query succeeds for signed-in users
  await assertSucceeds(
    bobDb.collection("leaderboard").where("visibility", "==", "PUBLIC").get()
  );

  // Unfiltered query on top-level collection MUST fail
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot overwrite Alice's leaderboard entry
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({ classicHighScore: 100, updatedAt: new Date(Date.now() - 1000) })
  );

  // Alice cannot GET Bob's PRIVATE record
  await assertFails(aliceDb.collection("leaderboard").doc(BOB_UID).get());

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      classicHighScore: 5000,
      updatedAt: future,
    })
  );

  // Invalid difficulty rejected
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      difficulty: "GODMODE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("GiftCodes: unauth denied, list/create/delete denied, single-use atomic redeem works once, reuse & tamper denied", async () => {
  const SAMPLE_HASH = "a".repeat(64);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  // Seed gift code strictly via admin bypass (simulating backend upload)
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("giftCodes").doc(SAMPLE_HASH).set({
      active: true,
      maxUses: 1,
      usedCount: 0,
      rewardCoins: 4000,
      unlockAllRealms: true,
      unlockAllBlockStyles: true,
      unlockAllSkins: true,
      unlockAllLevels: true,
      bonusPowerUps: 10,
      rewardLabel: "Edición Completa + 4000 monedas",
      createdAt: now,
    });
  });

  // Unauthenticated cannot read or redeem
  await assertFails(unauthDb.collection("giftCodes").doc(SAMPLE_HASH).get());

  // Signed-in users CANNOT list, create, or delete gift codes
  await assertFails(aliceDb.collection("giftCodes").get());
  await assertFails(
    aliceDb.collection("giftCodes").doc("b".repeat(64)).set({
      active: true,
      maxUses: 100,
      usedCount: 0,
      rewardCoins: 999999,
      unlockAllRealms: true,
      unlockAllBlockStyles: true,
      unlockAllSkins: true,
      unlockAllLevels: true,
      bonusPowerUps: 99,
      rewardLabel: "Fake",
      createdAt: now,
    })
  );
  await assertFails(aliceDb.collection("giftCodes").doc(SAMPLE_HASH).delete());

  // Cannot tamper with rewardCoins or skip active=false on final use
  await assertFails(
    aliceDb.collection("giftCodes").doc(SAMPLE_HASH).update({
      rewardCoins: 99999,
      usedCount: 1,
      active: false,
      lastRedeemedBy: ALICE_UID,
      lastRedeemedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("giftCodes").doc(SAMPLE_HASH).update({
      usedCount: 1,
      active: true,
      lastRedeemedBy: ALICE_UID,
      lastRedeemedAt: now,
    })
  );

  // Alice reads exact hash & performs legitimate single-use redemption + receipt creation
  await assertSucceeds(aliceDb.collection("giftCodes").doc(SAMPLE_HASH).get());
  await assertSucceeds(
    aliceDb.collection("giftCodes").doc(SAMPLE_HASH).update({
      usedCount: 1,
      active: false,
      lastRedeemedBy: ALICE_UID,
      lastRedeemedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("giftCodes").doc(SAMPLE_HASH).collection("redemptions").doc(ALICE_UID).set({
      userId: ALICE_UID,
      codeHash: SAMPLE_HASH,
      redeemedAt: now,
    })
  );

  // Second user (Bob) CANNOT redeem an already-spent single-use code!
  await assertFails(
    bobDb.collection("giftCodes").doc(SAMPLE_HASH).update({
      usedCount: 2,
      active: false,
      lastRedeemedBy: BOB_UID,
      lastRedeemedAt: now,
    })
  );

  // Alice CANNOT overwrite or delete her redemption receipt
  await assertFails(
    aliceDb.collection("giftCodes").doc(SAMPLE_HASH).collection("redemptions").doc(ALICE_UID).delete()
  );
  // Bob CANNOT read Alice's redemption receipt
  await assertFails(
    bobDb.collection("giftCodes").doc(SAMPLE_HASH).collection("redemptions").doc(ALICE_UID).get()
  );
});
