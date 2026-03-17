# Student File Record App

Welcome to the **Student File Record App** repository! 

## 📱 About the App
This is an Android application that allows students to upload, view, and manage their documents. It also includes an administrator role that allows admins to view and manage all student records centrally.

### ✨ Key Features
* **Student Role:** Students can securely log in (via Firebase Auth), upload their documents/files, and view their own uploaded files. 
* **Admin Role:** Administrators can log in to access the Dashboard. They can view the total number of students and see all files uploaded by any student.
* **Per-User Data Isolation:** Students can only see their own files, while admins have full access.
* **Local Storage / Firebase:** The app utilizes Firebase for authentication and database management (Firestore), and supports file storage for saving student documents.
* **Room Database:** Caching and local data management using AndroidX Room.

## 🚀 How to Run the App
1. Clone or download this repository.
2. Open the project in **Android Studio**.
3. Let Gradle sync naturally. The project includes all necessary dependencies in the `build.gradle` file.
4. Click **Run** to launch the application on an emulator or a physical device!

*(Note: The `google-services.json` file is kept in the repository to ensure you can build and run the app right after downloading. In a real-world production environment, always keep your Firebase configuration private.)*

## 🛠️ Technology Stack
* Android UI (XML & Material Design)
* Java/Kotlin
* Firebase (Auth, Firestore, Storage)
* Room Database
* Glide (Image loading)
* SwipeRefreshLayout, CardView, and RecyclerView

## 🤝 Contribution
Want to improve the app? Feel free to fork the repository, make changes, and open a Pull Request! You can use standard `git push` and `git pull` workflows to update and maintain the code.
