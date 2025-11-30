import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

admin.initializeApp();

/**
 * Cloud Function triggered when a new image is uploaded to Storage
 * Updates the couple's latestPhoto field and sends FCM notification
 */
export const onImageUpload = functions.storage.object().onFinalize(async (object) => {
  const filePath = object.name;
  const contentType = object.contentType;

  // Only process images
  if (!contentType || !contentType.startsWith("image/")) {
    console.log("Not an image, skipping");
    return null;
  }

  // Check if this is a chat image or moment image
  if (!filePath || (!filePath.includes("chat_images/") && !filePath.includes("moments_images/"))) {
    console.log("Not a chat or moments image, skipping");
    return null;
  }

  try {
    // Extract pairId from file path (e.g., chat_images/{pairId}/{filename})
    const pathParts = filePath.split("/");
    if (pathParts.length < 2) {
      console.log("Invalid file path structure");
      return null;
    }

    const pairId = pathParts[1];
    const imageUrl = `https://firebasestorage.googleapis.com/v0/b/${object.bucket}/o/${encodeURIComponent(filePath)}?alt=media`;

    console.log(`Processing image upload for couple: ${pairId}`);

    // Get the couple document to find out who uploaded
    const coupleRef = admin.firestore().collection("couples").doc(pairId);
    const coupleDoc = await coupleRef.get();

    if (!coupleDoc.exists) {
      console.log("Couple document not found");
      return null;
    }

    const coupleData = coupleDoc.data();
    const userA = coupleData?.userA;
    const userB = coupleData?.userB;

    // We need to determine who uploaded this (from recent messages or moments)
    // For now, we'll update latestPhoto with a timestamp
    // The sender will be determined on the client side

    // Update latestPhoto in couple document
    await coupleRef.update({
      latestPhoto: {
        url: imageUrl,
        timestamp: admin.firestore.FieldValue.serverTimestamp(),
      },
    });

    console.log("Updated latestPhoto in couple document");

    // Get FCM tokens for both users
    const userADoc = await admin.firestore().collection("users").doc(userA).get();
    const userBDoc = await admin.firestore().collection("users").doc(userB).get();

    const tokens: string[] = [];
    const userAToken = userADoc.data()?.fcmToken;
    const userBToken = userBDoc.data()?.fcmToken;

    if (userAToken) tokens.push(userAToken);
    if (userBToken) tokens.push(userBToken);

    if (tokens.length === 0) {
      console.log("No FCM tokens found for users");
      return null;
    }

    // Send FCM data message to trigger widget update
    const payload = {
      data: {
        type: "LATEST_PHOTO_UPDATE",
        imageUrl: imageUrl,
        pairId: pairId,
        timestamp: Date.now().toString(),
      },
    };

    await admin.messaging().sendToDevice(tokens, payload);

    console.log("Sent FCM notification to update widgets");

    return null;
  } catch (error) {
    console.error("Error processing image upload:", error);
    return null;
  }
});

/**
 * Cloud Function to send notification when a new message is sent
 */
export const onNewMessage = functions.firestore
  .document("couples/{pairId}/messages/{messageId}")
  .onCreate(async (snap, context) => {
    const message = snap.data();
    const pairId = context.params.pairId;
    const senderId = message.senderId;

    try {
      // Get couple data to find the recipient
      const coupleDoc = await admin.firestore().collection("couples").doc(pairId).get();
      const coupleData = coupleDoc.data();

      if (!coupleData) {
        return null;
      }

      const recipientId = coupleData.userA === senderId ? coupleData.userB : coupleData.userA;

      // Get sender and recipient data
      const senderDoc = await admin.firestore().collection("users").doc(senderId).get();
      const recipientDoc = await admin.firestore().collection("users").doc(recipientId).get();

      const senderName = senderDoc.data()?.name || "Your partner";
      const recipientToken = recipientDoc.data()?.fcmToken;

      if (!recipientToken) {
        console.log("Recipient has no FCM token");
        return null;
      }

      let notificationTitle = `${senderName}`;
      let notificationBody = "";

      if (message.type === "TEXT") {
        notificationBody = message.text;
      } else if (message.type === "IMAGE") {
        notificationBody = "Sent a photo";
      } else if (message.type === "AFFECTION") {
        notificationBody = `Sent you ${message.text}`;
      }

      const payload = {
        notification: {
          title: notificationTitle,
          body: notificationBody,
        },
        data: {
          type: "NEW_MESSAGE",
          title: notificationTitle,
          body: notificationBody,
          screen: "chat",
        },
      };

      await admin.messaging().sendToDevice(recipientToken, payload);

      console.log("Sent new message notification");

      return null;
    } catch (error) {
      console.error("Error sending new message notification:", error);
      return null;
    }
  });

/**
 * Cloud Function to send notification when a new moment is added
 */
export const onNewMoment = functions.firestore
  .document("couples/{pairId}/moments/{momentId}")
  .onCreate(async (snap, context) => {
    const moment = snap.data();
    const pairId = context.params.pairId;
    const uploadedBy = moment.uploadedBy;

    try {
      // Get couple data to find the recipient
      const coupleDoc = await admin.firestore().collection("couples").doc(pairId).get();
      const coupleData = coupleDoc.data();

      if (!coupleData) {
        return null;
      }

      const recipientId = coupleData.userA === uploadedBy ? coupleData.userB : coupleData.userA;

      // Get sender and recipient data
      const uploaderDoc = await admin.firestore().collection("users").doc(uploadedBy).get();
      const recipientDoc = await admin.firestore().collection("users").doc(recipientId).get();

      const uploaderName = uploaderDoc.data()?.name || "Your partner";
      const recipientToken = recipientDoc.data()?.fcmToken;

      if (!recipientToken) {
        console.log("Recipient has no FCM token");
        return null;
      }

      const payload = {
        notification: {
          title: `${uploaderName} shared a moment`,
          body: moment.caption || "Check out this photo!",
        },
        data: {
          type: "NEW_MOMENT",
          title: `${uploaderName} shared a moment`,
          body: moment.caption || "Check out this photo!",
          screen: "moments",
        },
      };

      await admin.messaging().sendToDevice(recipientToken, payload);

      console.log("Sent new moment notification");

      return null;
    } catch (error) {
      console.error("Error sending new moment notification:", error);
      return null;
    }
  });

/**
 * Cloud Function to clean up expired pairing codes
 */
export const cleanupExpiredPairingCodes = functions.pubsub
  .schedule("every 24 hours")
  .onRun(async (context) => {
    const now = Date.now();
    const pairingCodesRef = admin.firestore().collection("pairingCodes");

    try {
      const expiredCodes = await pairingCodesRef
        .where("expiresAt", "<", now)
        .get();

      const batch = admin.firestore().batch();
      expiredCodes.docs.forEach((doc) => {
        batch.delete(doc.ref);
      });

      await batch.commit();

      console.log(`Deleted ${expiredCodes.size} expired pairing codes`);

      return null;
    } catch (error) {
      console.error("Error cleaning up expired pairing codes:", error);
      return null;
    }
  });
