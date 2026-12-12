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

test("Unauthenticated user: cannot read or write user profile or history", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("history").get());
});

test("Authenticated owner: can create and update profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Profile creation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Profile update (displayName and updatedAt)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Smith",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject modifying createdAt or userId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      userId: "hacker_uid",
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user access: Bob cannot read or modify Alice's profile or history", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
    await context.firestore().collection("users").doc(ALICE_UID).collection("history").doc("scheme_1").set({
      userId: ALICE_UID,
      schemeId: "scheme_1",
      schemeName: "Central Sector Scheme",
      provider: "Ministry of Education",
      estimatedSavings: 20000,
      openedAt: new Date(Date.now() - 10000),
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("history").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("history").doc("scheme_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("history").doc("scheme_1").update({
      estimatedSavings: 50000,
    })
  );
});

test("Authenticated owner: can create, update, list and delete history entries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Add history item
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("scheme_1").set({
      userId: ALICE_UID,
      schemeId: "scheme_1",
      schemeName: "Central Sector Scheme",
      provider: "Ministry of Education",
      estimatedSavings: 20000,
      openedAt: created,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List history items
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").get()
  );

  // Update existing history item (e.g. re-opened)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("scheme_1").update({
      openedAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Delete history item
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("scheme_1").delete()
  );

  // Reject negative savings or missing fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("scheme_2").set({
      userId: ALICE_UID,
      schemeId: "scheme_2",
      schemeName: "Invalid Scheme",
      provider: "Govt",
      estimatedSavings: -500, // Invalid: negative
      openedAt: created,
      createdAt: created,
      updatedAt: created,
    })
  );
});
