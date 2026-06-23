# EduAssess

EduAssess is a localized Android assessment application designed for educators and students. Built directly with Jetpack Compose and Room Database, it functions perfectly offline on any Android device without requiring internet connectivity or costly cloud database services.

## Features

- **Offline Support**: Operates entirely offline with a local SQLite backend via Room Database.
- **Admin Dashboard**: Easy-to-use control center for creating custom exams, reviewing submissions, viewing detailed logs, and adding new users (both teachers and students).
- **Student Dashboard**: Secure test-taking interface ensuring a streamlined sequence without interruptions.
- **Multiple Question Types**: Include Multiple Choice, True/False, Fill in the Blanks, and more.
- **Automatic Grading**: Automatic tracking for exact answers, with support for manual grading for complex or subjective questions.
- **Role Management**: Pre-configured user roles (Students, Admins, Super Admin).

## Installation

You can compile and build the Android application via Android Studio or the command line directly. 
1. `gradle assembleDebug` to build the app
2. Use Android Studio / emulator or transfer the Output `.apk` to a physical Android device.

## Initial Setup

1. **Local Access Only**: When installed, log in with the following default Super Admin credentials to initiate your environment setup:
   - **Username**: `SupahAdmin`
   - **Password**: `SupahAdmin`
2. Through the SupahAdmin portal, you can register unique Admin accounts for your institution, and delete the `SupahAdmin` entry if desired.

## Open Source Publication

This project has been purged of any secrets, personal configuration files, external API usages, and cloud connectivity scripts to make it perfectly safe for public deployment and GitHub distribution.
Though if you want further help with the setup or have any questions, feel free to reach out. I'm almost always available.