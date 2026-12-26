# PulseFit Gym

An Android app for managing gym memberships, built with Java, XML layouts and Firebase.

## Features

- Register and log in with email and password
- Admin: insert, find, update and delete members
- Membership payment calculator with extras and discounts
- Reports for members and payments
- Input validation on every form

## Setup

1. Open the project in Android Studio.
2. Create a Firebase project and add an Android app with the package name `com.pulsefit.gym`.
3. Download `google-services.json` into the `app` folder.
4. Turn on Email/Password sign-in and create a Cloud Firestore database.
5. Publish the rules in `firestore.rules`.
6. Run the app on an emulator or a phone with Android 7.0 or later.

To make an account an admin, change its `role` field in the `users` collection to `admin`.

## Tests

```
gradlew test
```
