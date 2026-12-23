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

test("Unauthenticated user cannot read or write any user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("habits").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("habits").doc("habit_1").set({
      userId: ALICE_UID,
      title: "Morning Elixir",
      category: "RITUAL",
      iconKey: "water_drop",
      targetPerWeek: 7,
      completedDates: [],
      archived: false,
      sortOrder: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("hydrationLogs").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("reminders").get());
});

test("Owner can create, update, list, and delete habits; rejects ghost fields & future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("habits").doc("habit_1");

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      title: "Sunlit Breathwork",
      category: "MINDFULNESS",
      iconKey: "self_improvement",
      targetPerWeek: 7,
      reminderTime: "07:30",
      completedDates: ["2026-12-22"],
      archived: false,
      sortOrder: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("habits").get());

  await assertSucceeds(
    ref.update({
      completedDates: ["2026-12-21", "2026-12-22"],
      updatedAt: updated,
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("habits").doc("habit_ghost").set({
      userId: ALICE_UID,
      title: "Ghost",
      category: "RITUAL",
      iconKey: "spa",
      targetPerWeek: 5,
      completedDates: [],
      archived: false,
      sortOrder: 1,
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject @DocumentId 'id' inside doc body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("habits").doc("habit_id_leak").set({
      id: "habit_id_leak",
      userId: ALICE_UID,
      title: "Leak",
      category: "RITUAL",
      iconKey: "spa",
      targetPerWeek: 5,
      completedDates: [],
      archived: false,
      sortOrder: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    ref.update({
      title: "Tampered Time",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    ref.update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  await assertSucceeds(ref.delete());
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb.collection("users").doc(ALICE_UID).collection("habits").doc("h1").set({
      userId: ALICE_UID,
      title: "Private Ritual",
      category: "RITUAL",
      iconKey: "spa",
      targetPerWeek: 7,
      completedDates: [],
      archived: false,
      sortOrder: 0,
      createdAt: created,
      updatedAt: created,
    });
    await adminDb.collection("users").doc(ALICE_UID).collection("hydrationLogs").doc("l1").set({
      userId: ALICE_UID,
      amountMl: 250,
      vesselLabel: "Crystal Coupe",
      dateKey: "2026-12-22",
      timeLabel: "09:15 AM",
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("habits").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("habits").doc("h1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("habits").doc("h1").delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("hydrationLogs").get());
});

test("Owner can manage profile, hydration logs, and reminder schedules within bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 4000);

  const profileRef = aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("settings");
  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      displayName: "Atelier Guest",
      dailyHydrationGoalMl: 2500,
      preferredTheme: "OBSIDIAN_GOLD",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid theme
  await assertFails(
    profileRef.update({
      preferredTheme: "NEON_SLOP",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const logRef = aliceDb.collection("users").doc(ALICE_UID).collection("hydrationLogs").doc("log_1");
  await assertSucceeds(
    logRef.set({
      userId: ALICE_UID,
      amountMl: 350,
      vesselLabel: "Fluted Carafe",
      dateKey: "2026-12-22",
      timeLabel: "10:05 AM",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject out-of-range volume
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("hydrationLogs").doc("log_bad").set({
      userId: ALICE_UID,
      amountMl: 9999,
      vesselLabel: "Pool",
      dateKey: "2026-12-22",
      timeLabel: "10:05 AM",
      createdAt: created,
      updatedAt: created,
    })
  );

  const remRef = aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_1");
  await assertSucceeds(
    remRef.set({
      userId: ALICE_UID,
      label: "Morning Hydration",
      kind: "HYDRATION",
      hour: 8,
      minute: 30,
      daysOfWeek: [1, 2, 3, 4, 5, 6, 7],
      enabled: true,
      message: "Begin your day with a crystalline glass of water.",
      requestCode: 1001,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    remRef.update({
      enabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
