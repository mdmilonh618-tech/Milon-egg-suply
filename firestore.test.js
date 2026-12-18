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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated access denied across all user subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("shops").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("capitalEntries").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("suppliers").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("farmPurchases").get());
});

test("Authenticated SR owner can create and update profile, shops, transactions, capital, suppliers, and farm purchases", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Md Milon Mia",
      email: "milon@example.com",
      roleTitle: "এসআর",
      businessName: "Milon Fresh Egg Supply",
      godownCases: 298,
      godownLoosePieces: 0,
      vanCases: 0,
      vanLoosePieces: 0,
      monthlyProfitTarget: 50000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      monthlyProfitTarget: 60000,
      godownCases: 290,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shops").doc("shop_1").set({
      userId: ALICE_UID,
      localId: 1,
      name: "রহিম স্টোর",
      routeName: "সদর রোড",
      phone: "01700000000",
      dueAmount: 1500,
      distanceMeters: 420,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      localId: 1,
      txType: "ORDER",
      shopId: "1",
      shopName: "রহিম স্টোর",
      casesCount: 5,
      piecesCount: 150,
      ratePerCase: 3600,
      totalAmount: 18000,
      paidAmount: 15000,
      dueAmount: 3000,
      profitAmount: 1200,
      status: "PENDING",
      synced: true,
      note: "Broiler Egg",
      dateKey: "2026-12-16",
      monthKey: "2026-12",
      createdAtMillis: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("capitalEntries").doc("cap_1").set({
      userId: ALICE_UID,
      localId: 1,
      entryType: "INITIAL",
      direction: "IN",
      amount: 50000,
      sourceOrReason: "প্রাথমিক মূলধন",
      note: "",
      paymentMethod: "নগদ",
      supplierName: "",
      chalanNumber: "",
      referenceCode: "CAP-00001",
      idempotencyKey: "cap_1",
      deleted: false,
      dateKey: "2026-12-16",
      timestampMillis: Date.now() - 5000,
      syncStatus: "SYNCED",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("suppliers").doc("sup_1").set({
      userId: ALICE_UID,
      localId: 1,
      name: "রহিম ফার্ম",
      phone: "01800000000",
      address: "",
      totalPurchasedAmount: 2700,
      totalPaidAmount: 1700,
      dueAmount: 1000,
      updatedAtMillis: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("farmPurchases").doc("stk_1").set({
      userId: ALICE_UID,
      localId: 1,
      chalanNumber: "CH-101",
      supplierId: 1,
      supplierName: "রহিম ফার্ম",
      casesCount: 10,
      loosePieces: 0,
      piecesPerCase: 30,
      totalPieces: 300,
      pricePerEggPoisha: 900,
      totalPurchaseCost: 2700,
      paidAgainstChalan: 1700,
      dueAgainstChalan: 1000,
      note: "",
      deleted: false,
      dateKey: "2026-12-16",
      timestampMillis: Date.now() - 5000,
      idempotencyKey: "stk_1",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject ghost @DocumentId 'id' injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_2").set({
      id: "tx_2",
      userId: ALICE_UID,
      txType: "EXPENSE",
      shopName: "ভ্যান ভাড়া",
      casesCount: 0,
      piecesCount: 0,
      ratePerCase: 0,
      totalAmount: 500,
      paidAmount: 500,
      dueAmount: 0,
      profitAmount: -500,
      status: "COMPLETED",
      synced: true,
      dateKey: "2026-12-16",
      monthKey: "2026-12",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const created = new Date(Date.now() - 10000);
    await db.collection("users").doc(ALICE_UID).collection("shops").doc("alice_shop").set({
      userId: ALICE_UID,
      localId: 1,
      name: "Alice Shop",
      routeName: "Route A",
      dueAmount: 500,
      distanceMeters: 200,
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("shops").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("capitalEntries").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("suppliers").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("farmPurchases").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("shops").doc("alice_shop").delete());
});
