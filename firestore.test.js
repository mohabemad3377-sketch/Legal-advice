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
const DEV_ADMIN_UID = "dev_admin_001";
const DEV_ADMIN_EMAIL = "mohab.emad6677@gmail.com";
const VALID_SHA256 = "a".repeat(64);
const VALID_SIG = "0.10,0.20;0.45,0.55;0.80,0.40";
const VALID_ID_IMG = "B".repeat(220);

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
    signerName: "أحمد محمود علي",
    signatureVector: VALID_SIG,
    documentHash: VALID_SHA256,
    signedAt: pastTime,
    createdAt: pastTime,
    updatedAt: pastTime,
    ...overrides,
  };
}

function validMemberRequestPayload(uid, overrides = {}) {
  const pastTime = new Date(Date.now() - 2000);
  return {
    userId: uid,
    fullName: "سارة محمد إبراهيم",
    email: "sara@example.com",
    phone: "01022334455",
    nationalIdNumber: "29504120101234",
    governorate: "القاهرة",
    preferredService: "خدمات مركز الأورام التخصصي",
    idFrontBase64: VALID_ID_IMG,
    idBackBase64: VALID_ID_IMG,
    notes: "طلب عضوية لتنسيق ملف الأورام والاستشارات.",
    status: "PENDING_REVIEW",
    documentHash: VALID_SHA256,
    submittedAt: pastTime,
    updatedAt: pastTime,
    ...overrides,
  };
}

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

test("Unauthenticated user cannot read or write profiles, bookings, or member_requests", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookings").get());
  await assertFails(unauthDb.collection("member_requests").get());
  await assertFails(unauthDb.collection("member_requests").doc(ALICE_UID).set(validMemberRequestPayload(ALICE_UID)));
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bookings").doc("b_1").set(validBookingPayload(ALICE_UID))
  );
});

test("Authenticated owner: valid UserProfile verification update succeeds and rejects ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const pastTime = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "مهاب عماد",
      email: "mohab@example.com",
      privacyConsentAccepted: false,
      esignatureConsentAccepted: false,
      accountVerified: false,
      createdAt: pastTime,
      updatedAt: pastTime,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phone: "01099887766",
      governorate: "القاهرة",
      preferredArea: "خدمات مركز الأورام التخصصي",
      privacyConsentAccepted: true,
      esignatureConsentAccepted: true,
      accountVerified: true,
      defaultSignatureVector: VALID_SIG,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Signed booking create, allowed updates, and tamper-resistance locks succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bookingRef = aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("booking_101");

  await assertSucceeds(bookingRef.set(validBookingPayload(ALICE_UID)));

  await assertFails(bookingRef.update({ signatureVector: "0.00,0.00;0.99,0.99", updatedAt: new Date(Date.now() - 1500) }));
  await assertFails(bookingRef.update({ documentHash: "b".repeat(64), updatedAt: new Date(Date.now() - 1500) }));
  await assertFails(bookingRef.update({ signedAt: new Date(Date.now() - 1500), updatedAt: new Date(Date.now() - 1500) }));

  await assertSucceeds(
    bookingRef.update({
      paymentReference: "IPN-9845123",
      status: "UNDER_REVIEW",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bookingRef.update({
      clientNotes: "تم إرفاق تفاصيل العقد، الموعد مناسب جداً.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bookingRef.update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    bookingRef.update({
      clientNotes: "محاولة تعديل بعد الإلغاء",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Rejects missing signature, invalid SHA-256 hash, @DocumentId 'id', and future signedAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bookings = aliceDb.collection("users").doc(ALICE_UID).collection("bookings");

  await assertFails(bookings.doc("b_nosig").set(validBookingPayload(ALICE_UID, { signatureVector: "" })));
  await assertFails(bookings.doc("b_badhash").set(validBookingPayload(ALICE_UID, { documentHash: "not-sha256" })));
  await assertFails(bookings.doc("b_id").set(validBookingPayload(ALICE_UID, { id: "b_id" })));
  await assertFails(bookings.doc("b_conf").set(validBookingPayload(ALICE_UID, { status: "CONFIRMED" })));
  await assertFails(
    bookings.doc("b_future").set(validBookingPayload(ALICE_UID, { signedAt: new Date(Date.now() + 60000) }))
  );
});

test("Cross-user isolation: Bob cannot read, create, update, or delete Alice's bookings or member_request", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).collection("bookings").doc("alice_booking").set(validBookingPayload(ALICE_UID));
    await context.firestore().collection("member_requests").doc(ALICE_UID).set(validMemberRequestPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceBookings = bobDb.collection("users").doc(ALICE_UID).collection("bookings");

  await assertFails(aliceBookings.get());
  await assertFails(aliceBookings.doc("alice_booking").get());
  await assertFails(aliceBookings.doc("bob_spoof").set(validBookingPayload(BOB_UID)));
  await assertFails(aliceBookings.doc("alice_booking").update({ status: "CANCELLED", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceBookings.doc("alice_booking").delete());

  // Bob cannot list or view or approve Alice's National ID member request
  await assertFails(bobDb.collection("member_requests").get());
  await assertFails(bobDb.collection("member_requests").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("member_requests").doc(ALICE_UID).update({
      status: "APPROVED",
      reviewedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Member onboarding: prevents self-approval, blocks unverified admin email spoof, allows verified developer review & resubmission", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceReqRef = aliceDb.collection("member_requests").doc(ALICE_UID);

  // Applicant cannot self-approve or submit malformed National ID
  await assertFails(aliceReqRef.set(validMemberRequestPayload(ALICE_UID, { status: "APPROVED" })));
  await assertFails(aliceReqRef.set(validMemberRequestPayload(ALICE_UID, { nationalIdNumber: "12345" })));

  // Valid submission succeeds
  await assertSucceeds(aliceReqRef.set(validMemberRequestPayload(ALICE_UID)));

  // Spoofed admin token with email_verified: false MUST fail
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: DEV_ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofAdminDb.collection("member_requests").get());
  await assertFails(
    spoofAdminDb.collection("member_requests").doc(ALICE_UID).update({
      status: "APPROVED",
      reviewerEmail: DEV_ADMIN_EMAIL,
      reviewedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Verified Developer Admin CAN list all requests, reject with reason, and later approve
  const devAdminDb = testEnv.authenticatedContext(DEV_ADMIN_UID, {
    email: DEV_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(devAdminDb.collection("member_requests").orderBy("submittedAt", "desc").get());
  await assertSucceeds(
    devAdminDb.collection("member_requests").doc(ALICE_UID).update({
      status: "REJECTED",
      reviewerEmail: DEV_ADMIN_EMAIL,
      reviewNotes: "يرجى إعادة تصوير ظهر البطاقة بوضوح أكبر.",
      reviewedAt: new Date(Date.now() - 800),
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Admin cannot overwrite applicant's National ID or nationalIdNumber
  await assertFails(
    devAdminDb.collection("member_requests").doc(ALICE_UID).update({
      nationalIdNumber: "29999999999999",
      status: "APPROVED",
      reviewedAt: new Date(Date.now() - 700),
      updatedAt: new Date(Date.now() - 700),
    })
  );

  // Rejected applicant CAN resubmit with updated ID image and status PENDING_REVIEW
  await assertSucceeds(
    aliceReqRef.update({
      idBackBase64: "C".repeat(250),
      status: "PENDING_REVIEW",
      documentHash: "c".repeat(64),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin approves resubmitted request
  await assertSucceeds(
    devAdminDb.collection("member_requests").doc(ALICE_UID).update({
      status: "APPROVED",
      reviewerEmail: DEV_ADMIN_EMAIL,
      reviewNotes: "تمت مراجعة البطاقة والموافقة على العضوية.",
      reviewedAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
