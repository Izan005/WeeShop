# WeeShop 🛒

A modern, real-time shared shopping list application built with **Jetpack Compose** and **Supabase**.

## 📌 Overview

WeeShop is designed to simplify household management by allowing users to create and manage shopping lists collaboratively. Whether you are living with roommates, family members, or organizing a party, WeeShop ensures everyone is on the same page regarding what needs to be bought.

The app leverages **Supabase** for real-time synchronization, authentication, and secure data storage, providing a seamless experience across multiple devices.

---

## 🚀 Technologies

This project utilizes the latest Android development standards and modern cloud infrastructure:

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
- **Architecture:** MVVM (Model-ViewModel-View)
- **Backend-as-a-Service:** [Supabase](https://supabase.com/)
    - **PostgreSQL:** For instant APIs and data management.
    - **Supabase Auth:** For secure user authentication.
    - **Realtime:** For instant updates across shared lists.
- **Dependency Injection:** Manual/Factory pattern (consistent with current architecture).
- **Navigation:** Compose Navigation with NavHost.

---

## Project Modules

The application is structured around three core pillars:

### Products
The product catalog allows users to define items that can be added to any shopping list. 
- **Global Catalog:** Search and reuse common products.
- **Editing:** Full CRUD capabilities for maintaining item details.

### Families (Groups)
The "Family" concept represents collaborative groups.
- **Shared Space:** A Family acts as a workspace where multiple users can access the same lists.
- **Member Management:** Invite users to join your family or leave a group.

### Lists
The heart of the application where shopping planning happens.
- **Collaborative Shopping:** Real-time updates when an item is added, checked off, or removed.
- **Family Assignment:** Lists are tied to specific Families, ensuring privacy and organization.
- **Active Tracking:** Clearly distinguish between items still needed and those already in the cart.

---

## Getting Started (If you want to make your own WeeShop)

*(Placeholder for future development)*

1. Clone the repository.
2. Set up your Supabase project credentials in `SupabaseClient.kt`.
3. Build and run the `:app` module.

---

*This README is a draft for the WeeShop project development phase. It may change in future pushes*
