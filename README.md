# 👨‍👩‍👧‍👦 Family Fund – Community Contribution Management App

Family Fund is an Android application designed to help families and small communities manage monthly contributions, payment records, and financial assistance in one place.

The application provides separate interfaces for **Members and Administrators**, allowing members to submit monthly payment requests while administrators manage contributions, verify payments, maintain records, and handle community loans.

The main goal is to make community financial management transparent, organized, and easy to maintain.

## ✨ Key Features

- **Role-Based Access:** Separate Member and Admin interfaces with different permissions.
- **Monthly Contributions:** Maintain fixed monthly contribution records for every member.
- **Payment Requests:** Members can submit payment details to administrators for verification.
- **Payment Verification:** Administrators can review, approve, or reject payment requests.
- **Payment History:** Maintain monthly payment records and pending contribution details.
- **Loan Management:** Manage financial assistance requests, approvals, and repayment records.
- **Community Overview:** Members can view relevant community funding and loan information.
- **Import & Export:** Administrators can manage and export financial records.
- **Real-Time Synchronization:** Keep data updated across multiple users.
- **Loading & Error Handling:** Separate UI states for loading, success, and error scenarios.
- **Shimmer UI:** Skeleton loading animations for a better user experience.

---

## 👤 Member Level

Members have access to their personal contribution records and community financial information.

### Member Features

- View personal contribution summary on the Home screen.
- Check current month's payment status.
- Submit monthly payment requests to the administrator.
- View monthly payment history.
- Apply for financial assistance through loan requests.
- View community loan records and repayment information.
- Manage personal profile information.

### 📱 Member App Screenshots

| Home | Payment History |
|:---:|:---:|
| <image src="https://github.com/user-attachments/assets/5d5177f4-9a5d-4e9e-853b-b0573704dd9f" width="300" height="667" alt="Member Home"/> | <img src="https://github.com/user-attachments/assets/e3929248-8a4f-4d1d-a68d-64ebe342bd39" width="300" height="667" alt="Payment History"/> |

| Loan | Payment Request |
|:---:|:---:|
| <img src="IMAGE_URL" width="300" height="667" alt="Member Loan"/> | <img src="IMAGE_URL" width="300" height="667" alt="Payment Request"/> |

| Profile |
|:---:|
| <img src="https://github.com/user-attachments/assets/cfc610e7-9dc7-447d-a441-c694223af9a4"  width="300" height="667" alt="Member Profile"/> |

---

## 👨‍💼 Admin Level

Administrators have complete control over community contribution records, member management, payment verification, and financial assistance.

### Admin Features

- View all registered community members.
- Monitor total collections and available fund balance.
- Track paid and pending members for the current month.
- Review and verify member payment requests.
- Approve or reject payment submissions.
- Maintain monthly contribution history.
- Manage member information and records.
- Review and manage loan applications.
- Approve loans and maintain repayment records.
- Monitor running loans and outstanding amounts.
- Import and export community financial records.
- View overall community funding information.

### 📱 Admin App Screenshots

| Admin Dashboard | Member Management |
|:---:|:---:|
| <img src="https://github.com/user-attachments/assets/e6e4471d-9a3b-4fb0-a46b-8353f7992446" width="300" height="667" alt="Admin Dashboard"/> | <img src="IMAGE_URL" width="300" height="667" alt="Member Management"/> |

| Payment Verification | Member Payment History |
|:---:|:---:|
| <img src="https://github.com/user-attachments/assets/7ff74505-b20f-40b4-85b0-6c881cb353d5" width="300" height="667" alt="Payment Verification"/> | <img src="IMAGE_URL" width="300" height="667" alt="Member Payment History"/> |

| Loan Management | Loan Details |
|:---:|:---:|
| <img src="IMAGE_URL" width="300" height="667" alt="Loan Management"/> | <img src="IMAGE_URL" width="300" height="667" alt="Loan Details"/> |

| Import & Export | Admin Profile |
|:---:|:---:|
| <img src="IMAGE_URL" width="300" height="667" alt="Import & Export"/> | <img src="IMAGE_URL" width="300" height="667" alt="Admin Profile"/> |

---

## 💰 Payment Management Workflow

The application follows a request-based payment verification process.

1. A member submits their monthly contribution payment details.
2. The payment request is sent to the administrator.
3. The administrator reviews the submitted information.
4. The administrator approves or rejects the request.
5. Once approved, the member's monthly payment record is updated.
6. The updated status becomes visible in the member's payment history.

This approach helps maintain accurate and transparent contribution records.

---

## 🏦 Loan Management Workflow

Family Fund also supports financial assistance within the community.

- Members can submit loan applications.
- Administrators can review loan requests and proposed amounts.
- Administrators can manage loan approvals and maintain loan records.
- Members can view their loan information and repayment details.
- Administrators can monitor running loans and outstanding balances.

---

## 🛠️ Tech Stack

| Technology | Purpose |
|:---|:---|
| Kotlin | Programming Language |
| Jetpack Compose | UI Development |
| Material 3 | Design System |
| MVVM | Application Architecture |
| Firebase Realtime Database | Real-Time Data Storage |
| Firebase Authentication | User Authentication |
| Kotlin Coroutines | Asynchronous Programming |
| Kotlin Flow | Reactive Data Handling |
| StateFlow | UI State Management |
| Hilt / Dagger | Dependency Injection |
| Android Studio | Development Environment |

---

## 🧠 Technical Challenges & Learning

During development, I am focusing on:

- Managing multiple users with different access permissions.
- Implementing role-based navigation and functionality.
- Maintaining consistent payment records across different users.
- Handling real-time database synchronization.
- Designing scalable Firebase database structures.
- Managing payment verification workflows.
- Handling loan applications and repayment records.
- Implementing separate UI states for different screens.
- Improving loading experiences with shimmer animations.
- Maintaining clean and maintainable MVVM architecture.

One of the biggest challenges is maintaining data consistency between Member and Admin interfaces, especially when multiple users submit requests or update financial records.

---

## 🚀 Project Status

**Currently Under Development**

The application is being developed with a focus on improving financial record management, payment verification, loan management, data synchronization, and overall user experience.

---

## 👨‍💻 Developer

**Dabeer Ahmad**

- GitHub: [ahmaddabeer](https://github.com/ahmaddabeer)

---

*Built with Kotlin ❤️ and Jetpack Compose.*
