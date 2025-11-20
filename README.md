# Việc Nên Làm - Modern Android To-Do List 📝

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=Gradle&logoColor=white)

> **A robust task management application built with modern Android development standards.**

## 🌟 Introduction

**Việc Nên Làm** (Things to Do) is a native Android application designed to help users manage their daily tasks efficiently.
This project was developed as a **Final University Project** to demonstrate proficiency in Mobile Development, specifically focusing on **Clean Architecture**, **MVVM pattern**, and local data persistence.

## 📸 Screenshots

<p align="center">
  <img src="screenshots/home_screen.png" width="200" alt="Home Screen">
  <img src="screenshots/add_task.png" width="200" alt="Add Task">
  <img src="screenshots/del_task.png" width="200" alt="Dark Mode">
</p>

## 🛠 Tech Stack & Architecture

This project adheres to the **Google's Recommended App Architecture**:

* **Language**: Kotlin / Java
* **Architecture Pattern**: MVVM (Model-View-ViewModel)
* **Design Pattern**: Clean Architecture (Presentation - Domain - Data layers)
* **Local Database**: Room Database (SQLite abstraction)
* **Dependency Injection**: Hilt / Dagger
* **UI**: Material Design 3, XML Layouts (ViewBinding) / Jetpack Compose

## ✨ Key Features

* ✅ **Task Management**: Create, Read, Update, and Delete (CRUD) tasks.
* 🔍 **Smart Search**: Quickly find tasks by title or description.
* 📂 **Filtering**: Filter tasks by status (Active/Completed).
* 💾 **Offline Capability**: Data is persisted locally using Room Database.
* 🎨 **Modern UI**: Clean interface with Material Design components.
