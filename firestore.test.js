const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_client_001";
const BOB_UID = "bob_client_002";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validBookingPayload(uid, overrides = {}) {
  const pastTime = new Date(Date.now() - 2000);
  return {
    userId: uid,
    clientName: "أحمد محمود علي",
    clientEmail: "ahmed@example.com",
    clientPhone: "01012345678",
    packageId: "express_30",
    packageTitle: "الاستشارة الفورية السريعة",
    practiceArea: "القضايا المدنية والعقارات والشهر العقاري",
    format: "VIDEO",
    preferredDate: "2026-12-10",
    preferredSlot: "06:00 مساءً",
    caseSummary: "أرغب في مراجعة عقد بيع ابتدائي لشقة سكنية في القاهرة الجديدة قبل التوقيع.",
    promoCode: "MAHA10",
    discountAmountEgp: 65,
    finalPriceEgp: 585,
    paymentMethod: "INSTAPAY",
    status: "PENDING_PAYMENT",
    createdAt: pastTime,
    updatedAt: pastTime,
    ...overrides,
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

test("Unauthenticated user cannot read or write profiles or bookings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookings").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bookings").doc("b_1").set(validBookingPayload(ALICE_UID))
  );
});

test("Authenticated owner: valid UserProfile create and partial update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const pastTime = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "مهاب عماد",
      email: "mohab@example.com",
      createdAt: pastTime,
      updatedAt: pastTime,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phone: "01099887766",
      preferredArea: "تأسيس الشركات والعقود التجارية",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated owner: valid ConsultationBooking create, payment ref update, notes update, and cancel succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bookingRef = aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("booking_101");

  await assertSucceeds(bookingRef.set(validBookingPayload(ALICE_UID)));

  // Action 1: Submit payment reference
  await assertSucceeds(
    bookingRef.update({
      paymentReference: "IPN-9845123",
      status: "UNDER_REVIEW",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Update client notes
  await assertSucceeds(
    bookingRef.update({
      clientNotes: "تم إرفاق تفاصيل العقد، الموعد مناسب جداً.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Action 3: Cancel booking
  await assertSucceeds(
    bookingRef.update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Terminal state lock: cannot update once CANCELLED
  await assertFails(
    bookingRef.update({
      clientNotes: "محاولة تعديل بعد الإلغاء",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Rejects @DocumentId 'id' field, privilege escalation to CONFIRMED on create, future timestamps, and invalid price", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bookings = aliceDb.collection("users").doc(ALICE_UID).collection("bookings");

  // Cannot include 'id' field
  await assertFails(bookings.doc("b_id").set(validBookingPayload(ALICE_UID, { id: "b_id" })));

  // Cannot self-confirm on create
  await assertFails(bookings.doc("b_conf").set(validBookingPayload(ALICE_UID, { status: "CONFIRMED" })));

  // Cannot inject future timestamp
  await assertFails(
    bookings.doc("b_future").set(validBookingPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Cannot pass negative price
  await assertFails(bookings.doc("b_neg").set(validBookingPayload(ALICE_UID, { finalPriceEgp: -100 })));
});

test("Cross-user isolation: Bob cannot list, get, create, update, or delete Alice's bookings", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore()
      .collection("users").doc(ALICE_UID)
      .collection("bookings").doc("alice_booking")
      .set(validBookingPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceBookings = bobDb.collection("users").doc(ALICE_UID).collection("bookings");

  await assertFails(aliceBookings.get());
  await assertFails(aliceBookings.doc("alice_booking").get());
  await assertFails(aliceBookings.doc("bob_spoof").set(validBookingPayload(BOB_UID)));
  await assertFails(aliceBookings.doc("alice_booking").update({ status: "CANCELLED", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceBookings.doc("alice_booking").delete());
});

test("Client list query on owner's bookings subcollection succeeds", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore()
      .collection("users").doc(ALICE_UID)
      .collection("bookings").doc("b_1")
      .set(validBookingPayload(ALICE_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").get()
  );
});
