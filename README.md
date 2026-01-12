# Conference Registration System (Android)

An Android application developed as part of the **CENG443 Final Project**.  
The application enables participant registration and verification for a conference using a local database, camera integration, and MVVM architecture.

---

## Project Overview

The **Conference Registration System** consists of two main modules:

1. Participant Registration  
2. Participant Verification  

Participants can be registered with their personal information and a profile photo captured using the device camera. Registered participants can later be verified by their unique ID, with visual feedback provided through color-coded UI responses.

---

## Features

### Module A — Participant Registration
- Open conference web page via browser Intent
- Input participant details:
  - User ID (unique integer)
  - Full Name
  - Title (Spinner: Prof., Dr., Student)
  - Registration Type (RadioGroup)
- Capture profile photo using device camera
- Store participant data locally using Room (SQLite)
- Persistent storage of photo file path

### Module B — Participant Verification
- Search participants by ID
- Display participant details and profile photo (if available)
- Background color feedback:
  - RED → User not found
  - GREEN → Full Participant
  - BLUE → Student
  - ORANGE → None

### User Management (Admin Utility)
- List all registered participants
- Delete individual participants
- Delete all participants from the database

---

## Architecture

The project follows the **MVVM (Model–View–ViewModel)** architecture:

- **Model**
  - `User` (Room Entity)
  - `UserDao`
  - `AppDatabase`
- **Repository**
  - `UserRepository`
- **ViewModel**
  - `UserViewModel` (LiveData and Coroutines)
- **View**
  - `MainActivity`
  - `VerificationActivity`
  - `UserListActivity`

This structure ensures separation of concerns, lifecycle awareness, and maintainable code.

---

## Database Design (Room)

**Table: `users`**

| Field      | Type    | Description                         |
|-----------|---------|-------------------------------------|
| id        | Int     | Primary Key (Unique User ID)         |
| name      | String  | Full name of participant             |
| title     | String  | Academic/Professional title          |
| type      | Int     | Registration type (1/2/3)            |
| photoPath | String? | Local path of captured profile image |

---

## Camera Integration

- Camera is launched using the Activity Result API
- Photo is captured via the `TakePicture()` contract
- Image is stored in the application cache directory using FileProvider
- Only the file path is saved in the database
- The application remains stable if:
  - Camera permission is denied
  - Camera capture is cancelled

---

## Error Handling and Stability

- Invalid ID input is safely handled
- Duplicate ID insertion is prevented
- User-not-found cases do not crash the application
- Camera permission denial does not terminate the application
- Missing image files are handled gracefully

---

## How to Run

1. Clone the repository
2. Open the project in Android Studio
3. Perform Gradle Sync
4. Run the application on an emulator or physical device
5. Register participants via the main screen
6. Verify participants using the verification screen

---

## Tested Scenarios

- Successful registration with and without profile photo
- Duplicate ID insertion handling
- Participant verification success and failure
- Camera capture and cancellation
- Deleting individual users
- Deleting all users from the database

---

## Technologies Used

- Kotlin
- Android Jetpack (ViewModel, LiveData)
- Room Persistence Library
- SQLite
- Activity Result API
- FileProvider
- RecyclerView
- Material Components

---

## Notes

- This project was developed for academic purposes.
- The application fully complies with the scenario and grading rubric provided in the assignment specification.
- The repository contains the complete Android Studio project.

---

## Author

Name: Esra Dinçer
Student ID: 220201043
Course: CENG443  

---

## License

This project is intended for educational use only.
