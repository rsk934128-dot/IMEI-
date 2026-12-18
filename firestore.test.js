const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated users cannot read or write any user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("phone_records").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("phone_records")
      .doc("rec_1")
      .set({
        userId: ALICE_UID,
        deviceLabel: "My Phone",
        imei1: "490154203237518",
        imei1Valid: true,
        recordStatus: "SAFE",
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("imei_history").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("checklist_states").get()
  );
});

test("Owner can create, list, update status, and delete phone_records matching Kotlin payload", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("phone_records")
    .doc("rec_001");

  // Empty list query succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("phone_records").get()
  );

  // Create payload (no @DocumentId `id` field)
  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      deviceLabel: "My Samsung A55",
      brandModel: "Samsung Galaxy A55",
      imei1: "490154203237518",
      imei2: "356938035643809",
      imei1Valid: true,
      imei2Valid: true,
      purchaseDate: "2026-01-10",
      invoiceNumber: "INV-2026-44",
      notes: "Bashundhara City",
      recordStatus: "SAFE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Toggle status partial update
  await assertSucceeds(
    ref.update({
      recordStatus: "LOST",
      updatedAt: updated,
    })
  );

  // Reject ghost field
  await assertFails(
    ref.update({
      isAdmin: true,
      updatedAt: updated,
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    ref.update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Reject invalid IMEI format (14 digits)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("phone_records")
      .doc("rec_bad_imei")
      .set({
        userId: ALICE_UID,
        deviceLabel: "Bad Phone",
        imei1: "49015420323751",
        imei1Valid: false,
        recordStatus: "SAFE",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject @DocumentId `id` field in body
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("phone_records")
      .doc("rec_with_id")
      .set({
        id: "rec_with_id",
        userId: ALICE_UID,
        deviceLabel: "Extra ID",
        imei1: "490154203237518",
        imei1Valid: true,
        recordStatus: "SAFE",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Delete succeeds for owner
  await assertSucceeds(ref.delete());
});

test("Cross-user access is strictly denied across all subcollections", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("phone_records")
      .doc("bob_rec")
      .set({
        userId: BOB_UID,
        deviceLabel: "Bob Phone",
        imei1: "490154203237518",
        imei1Valid: true,
        recordStatus: "SAFE",
        createdAt: now,
        updatedAt: now,
      });
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("imei_history")
      .doc("bob_hist")
      .set({
        userId: BOB_UID,
        digits: "490154203237518",
        luhnValid: true,
        rbiAuthority: "BAPT",
        createdAt: now,
        updatedAt: now,
      });
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("checklist_states")
      .doc("lost_phone_gd")
      .set({
        userId: BOB_UID,
        checklistType: "LOST_GD",
        completedStepIds: ["find_imei"],
        caseNote: "GD #123",
        createdAt: now,
        updatedAt: now,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("phone_records").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("phone_records")
      .doc("bob_rec")
      .delete()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("imei_history").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("checklist_states")
      .doc("lost_phone_gd")
      .get()
  );
});

test("Owner can manage imei_history and checklist_states with strict timestamp bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);
  const futureTime = new Date(Date.now() + 60000);

  const histRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("imei_history")
    .doc("490154203237518");

  await assertSucceeds(
    histRef.set({
      userId: ALICE_UID,
      digits: "490154203237518",
      luhnValid: true,
      rbiAuthority: "BAPT (Germany)",
      sourceLabel: "Box check",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("imei_history")
      .doc("356938035643809")
      .set({
        userId: ALICE_UID,
        digits: "356938035643809",
        luhnValid: true,
        rbiAuthority: "BABT",
        createdAt: futureTime,
        updatedAt: futureTime,
      })
  );

  const checkRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("checklist_states")
    .doc("lost_phone_gd");

  await assertSucceeds(
    checkRef.set({
      userId: ALICE_UID,
      checklistType: "LOST_GD",
      completedStepIds: ["collect_imei", "file_gd"],
      caseNote: "Mirpur Thana GD-987",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    checkRef.update({
      completedStepIds: ["collect_imei", "file_gd", "block_sim"],
      updatedAt: updated,
    })
  );

  // Changing immutable checklistType rejected
  await assertFails(
    checkRef.update({
      checklistType: "BUY_USED",
      updatedAt: updated,
    })
  );
});
