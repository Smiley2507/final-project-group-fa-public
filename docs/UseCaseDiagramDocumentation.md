# Group FA: Use Case Diagram Documentation

## Project: Telehealth & Remote Consultation Hub

**Description:** An application facilitating real-time (video/chat) consultations between a Community Health Worker (CHW) in a remote village and a Doctor at a district hospital. The system supports sharing patient vitals and symptoms using standard FHIR data resources.

**Focus:** This diagram captures the complete functional requirements of the system, including core Telehealth features, authentication, and administration.

## 1. Actors

The system interacts with four primary actors, each with specific roles:

| Actor | Role Description | Key Focus |
|-------|------------------|-----------|
| **Patient** | The individual receiving care. Primarily interacts through the CHW but initiates the need for a consultation and views their own history. | Access to health records. |
| **CHW (Community Health Worker)** | The primary frontline user in the remote location. Responsible for patient registration, data collection, and managing the consultation session. | Data capture and session management. |
| **Doctor (District Hospital)** | The specialist providing remote consultation, diagnosis, and treatment recommendations. | Diagnosis, treatment, and formal documentation. |
| **Admin** | Manages the system and its users. Responsible for security, user provisioning, and monitoring. | System integrity and user management. |

## 2. System Boundary

The **"Telehealth & Remote Consultation Hub System"** boundary encompasses all use cases and operations.

## 3. Core Use Cases and FHIR Mappings

The use cases are grouped by functionality and explicitly mapped to the required FHIR data standards (Communication, CommunicationRequest, Encounter, Observation, ServiceRequest).

### A. Authentication & User Management

| Use Case | Actors | Description | Relationships |
|----------|--------|-------------|---------------|
| **Sign Up / Register** | Patient, CHW, Doctor | Process for new users to create an account. | |
| **Login** | All | Secure access to the system using credentials. | *Extends:* **Forgot Password/OTP** |
| **Update Profile** | All | Allows users to modify personal and contact details. | |
| **Manage User Accounts** | Admin | Create, modify, suspend, or delete CHW and Doctor accounts. | *Includes:* **Assign Role** |

### B. Consultation Workflow

| Use Case | Actors | Description | FHIR Mapping |
|----------|--------|-------------|--------------|
| **Initiate Consultation** | CHW, Patient | CHW starts the consultation process based on the patient's need. | **CommunicationRequest** |
| **Receive Consultation** | Doctor | Doctor is alerted to a new request and accepts the session. | **CommunicationRequest** |
| **Join Video/Chat Session** | CHW, Doctor | Establishes the real-time communication channel. | **Communication** |
| **Capture & Share Vitals** | CHW | Input and share patient vital signs (e.g., BP, Temp, HR). | **Observation** |
| **Share Symptoms** | CHW | Input and share the patient's chief complaints. | **Observation** |
| **View Patient Data** | CHW, Doctor | Access all shared vitals, symptoms, and existing patient records. | **Observation, Encounter** |
| **Provide Recommendation** | Doctor | Documents the diagnosis, follow-up, or prescriptions. | **ServiceRequest** |
| **Close Encounter** | Doctor | Formally ends the session and finalizes the consultation record. | **Encounter** |
| **View Consultation History** | Patient, CHW, Doctor | Access records of all past consultations. | **Encounter** |

### C. Administration & Monitoring

| Use Case | Actors | Description | Relationships |
|----------|--------|-------------|---------------|
| **Monitor System Health** | Admin | Check API status, server logs, and performance metrics. | |
| **View Activity Logs** | Admin | Review auditable actions (logins, consultations, data access) within the system. | |

## 4. Relationships

| Relationship | Notation | Description |
|--------------|----------|-------------|
| **Association** | Solid Line | Indicates that an Actor initiates or uses a Use Case. |
| **<<include>>** | Dashed Arrow | Specifies that a base Use Case *always* incorporates the functionality of the included Use Case (e.g., *Manage User Accounts* **includes** *Assign Role*). |
| **<<extend>>** | Dashed Arrow | Specifies that an extending Use Case *may* be invoked under specific conditions (e.g., *Login* **extends** *Forgot Password/OTP*). |

## System Administration

These tasks are performed by the Admin to keep the system running and secure.

| Actor | Use Case | Description | Relationship |
|-------|----------|-------------|--------------|
| **Admin** | **Manage User Accounts** | Create, edit, suspend, or delete CHW and Doctor accounts. | *Includes:* **Verify Credentials** |
| **Admin** | **Assign Roles & Permissions** | Define access levels for all users. | |
| **Admin** | **Monitor System Logs** | Track activity for security and auditing. | |

## 5. Conclusion

The **Telehealth & Remote Consultation Hub** system, as defined by this Use Case Diagram, establishes a **comprehensive, secure, and interoperable platform** for remote healthcare delivery.

The design successfully integrates the needs of three distinct user groups---the **Patient**, the frontline **CHW**, the clinical **Doctor**, and the supporting **Admin**---by defining clear workflows for:

- **Secure Access:** Robust **Authentication** and profile management for all actors.
- **Core Telehealth:** A complete **Consultation Lifecycle**, ranging from initial request and real-time video/chat sessions to final clinical documentation.
- **System Integrity:** Dedicated **Administration** use cases ensure ongoing system health, security, and user provisioning.

Crucially, the system is architected around **FHIR standards** (*Observation, Encounter, CommunicationRequest, ServiceRequest*). This adherence future-proofs the application, guaranteeing data integrity, interoperability with external clinical systems, and high-quality data capture necessary for effective remote diagnosis and care. The architecture is now ready for detailed class and sequence diagram development.

## Use Case Diagrams

![Use Case Diagram mob](media/Use%20Case%20Diagram%20mob.png)

![Use Case Diagram1 mob](media/Use%20Case%20Diagram1%20mob.png)

![Use Case Diagram1 mob](media/Use%20Case%20Diagram2%20mob.png)
