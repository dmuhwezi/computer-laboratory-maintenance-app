# Implementation Plan - CLMS Comprehensive Enhancements (Features 2 - 10)

This implementation plan covers the complete enhancement of the Computer Laboratory Maintenance System (CLMS), introducing Administrator Fault Review & Technician Assignment, Technician Repair Management & Evidence, Administrator Repair Verification, Secure Notes & Credentials Vault, Notification System, and Role-Based Permissions & Audit Trail.

## User Review Required

> [!IMPORTANT]
> - **Secure Credentials Vault**: Encrypted locally using Android Keystore / secure encryption with password masking and copy-to-clipboard protection.
> - **Multi-role Workflows**: Strict separation of duties (Lab Assistant reports, Administrator assigns & verifies, Technician documents repairs and provides before/after photographic proof).

## Proposed Changes

### [Component 1] Administrator Fault Review & Technician Assignment (Feature 2)
#### [MODIFY] [MainActivity.kt](file:///C:/Users/DEO/StudioProjects/computer-laboratory-maintenance-app/app/src/main/java/com/example/test/MainActivity.kt)
- Enhance Admin Fault Review interface to display all reports with reference numbers, photographs view with zoom / multi-image viewing.
- Implement "Assign Technician" dialog showing available technicians, workloads, and assignment instructions.
- Save assignments to `technician_assignments` collection, notify technician, and update fault report status to `Assigned`.

### [Component 2] Technician Repair Management & Photographic Evidence (Feature 3)
#### [MODIFY] [MainActivity.kt](file:///C:/Users/DEO/StudioProjects/computer-laboratory-maintenance-app/app/src/main/java/com/example/test/MainActivity.kt)
- Implement Technician Dashboard for assigned, in-progress, completed, and pending tasks.
- Implement comprehensive Repair Documentation Form (problem identified, diagnosis, parts replaced, repair notes, tests performed).
- Mandatory Before Repair, Parts Replaced, During Repair, and After Repair (Working Condition Verification with powered-on screen photo) photograph capture and upload to Firebase Storage.
- "Submit for Verification" action changing status to `Submitted for Administrator Verification`.

### [Component 3] Administrator Repair Verification (Feature 4)
#### [MODIFY] [MainActivity.kt](file:///C:/Users/DEO/StudioProjects/computer-laboratory-maintenance-app/app/src/main/java/com/example/test/MainActivity.kt)
- Create Administrator Repair Verification review screen showing side-by-side before-and-after photographs, technician test results, and replaced parts.
- Actions: **Approve Repair** (updates equipment status to `Working`, report status to `Closed/Verified`, records verifier & timestamp), **Reject Repair**, or **Request More Information**.
- Automated notifications to technician and reporting lab assistant.

### [Component 4] Secure Notes Management & Credentials Vault (Feature 5)
#### [NEW] [NotesManager.kt](file:///C:/Users/DEO/StudioProjects/computer-laboratory-maintenance-app/app/src/main/java/com/example/test/NotesManager.kt)
- Implement "My Notes" dashboard with categories (General Notes, Computer Info, Maintenance Notes, Network Info, Important Reminders, Custom Categories), search, pin, edit, delete, and created/modified timestamps.
- Implement "Secure Credentials" vault with encrypted storage, password show/hide, and copy-to-clipboard.

### [Component 5] Notification System & Audit Trail (Features 6 & 9)
#### [MODIFY] [MainActivity.kt](file:///C:/Users/DEO/StudioProjects/computer-laboratory-maintenance-app/app/src/main/java/com/example/test/MainActivity.kt)
- Implement real-time notifications collection for all 3 user roles (`notifications` collection) with read/unread status, title, description, timestamp, and report linking.
- Enforce strict role-based permissions and audit logging for all status changes and assignments.

## Verification Plan

### Automated Tests
- Run `gradle_build("app:assembleDebug")` to verify compilation and static analysis.

### Manual Verification
- Deploy to device/emulator and test:
  1. Lab Assistant submitting photographic fault report.
  2. Administrator viewing photos and assigning technician.
  3. Technician submitting repair documentation with before/after working photos.
  4. Administrator verifying and approving repair.
  5. Creating notes and managing secure credentials in the vault.
