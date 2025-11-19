# 📄 Telehealth & Remote Consultation Hub – SRS

**Version:** 1.0  
**Date:** 19-Nov-2025

---

## 📌 Table of Contents

1. [Executive Summary](#-executive-summary)
    
2. [Use Case Diagram Documentation](#-use-case-diagram-documentation)
    
    - [Actors](#actors)
        
    - [System Boundary](#system-boundary)
        
    - [Core Use Cases & FHIR Mapping](#core-use-cases--fhir-mapping)
        
    - [Relationships](#relationships)
        
    - [Use Case Diagrams](#use-case-diagrams)
        
3. [Class Diagram](#-class-diagram)
    
4. [Functional Requirements Specification (FRS)](#-functional-requirements-specification-frs)
    
5. [Non-Functional Requirements](#-non-functional-requirements)
    
6. [System Architecture & Data Flow](#-system-architecture--data-flow)
   
7. [UI Design](#-UI-design)
    


## 🏥 Executive Summary

The **Telehealth & Remote Consultation Hub** is a mobile-first system connecting **Community Health Workers (CHWs)** with **Doctors** via **real-time video and chat**.

**Objectives:**

- Instant remote consultations
    
- Structured patient data using **FHIR standards**
    
- Continuity of care in rural areas
    

**Workflow:**

1. CHW submits consultation request (**FHIR ServiceRequest**)
    
2. Doctor joins secure video/chat session (**FHIR Encounter**), CHWs share vitals (**FHIR Observation**)
    
3. Doctor provides recommendations/referrals (**ServiceRequest**) and finalizes the session
    

**Stakeholders:** CHWs, Doctors, Patients, Admins, HIS/IT teams, Public Health Programs

---

## 🗂 Use Case Diagram Documentation

### Actors

|Actor|Role|Key Focus|
|---|---|---|
|**Patient**|Receives care & views history|Access personal health records|
|**CHW**|Collects patient data & manages consultation|Data capture & session management|
|**Doctor**|Provides remote diagnosis & recommendations|Clinical decision-making & documentation|
|**Admin**|Manages users, security, and system monitoring|System integrity & user management|

---

### System Boundary

**Telehealth & Remote Consultation Hub System** includes:

- Authentication & User Management
    
- Consultation Workflow
    
- Data Capture (Vitals & Symptoms)
    
- Teleconsultation (Video + Chat)
    
- Administration & Monitoring    

---

### Core Use Cases & FHIR Mapping

|Use Case|Actors|Description|Relationships|
|---|---|---|---|
|Sign Up / Register|Patient, CHW, Doctor|Account creation|–|
|Login|All|Secure login|_Extends:_ Forgot Password/OTP|
|Update Profile|All|Edit personal/contact details|–|
|Manage User Accounts|Admin|Create/edit/suspend/delete accounts|_Includes:_ Assign Role|

|Use Case|Actors|Description|FHIR Mapping|
|---|---|---|---|
|Initiate Consultation|CHW, Patient|Start consultation|CommunicationRequest|
|Receive Consultation|Doctor|Accept consultation request|CommunicationRequest|
|Join Video/Chat Session|CHW, Doctor|Real-time session|Communication|
|Capture & Share Vitals|CHW|Record vitals|Observation|
|Share Symptoms|CHW|Record patient complaints|Observation|
|View Patient Data|CHW, Doctor|Access shared vitals/history|Observation, Encounter|
|Provide Recommendation|Doctor|Diagnosis, referrals, prescriptions|ServiceRequest|
|Close Encounter|Doctor|End session|Encounter|
|View Consultation History|Patient, CHW, Doctor|Past consultations|Encounter|

|Use Case|Actors|Description|Relationships|
|---|---|---|---|
|Monitor System Health|Admin|Check API/server performance|–|
|View Activity Logs|Admin|Audit system actions|–|
|Manage User Accounts|Admin|Create/edit/suspend/delete accounts|_Includes:_ Verify Credentials|
|Assign Roles & Permissions|Admin|Define access levels|–|

---

### Relationships

|Relationship|Notation|Description|
|---|---|---|
|Association|Solid Line|Actor initiates or uses Use Case|
|<>|Dashed Arrow|Base Use Case always includes another|
|<>|Dashed Arrow|Extending Use Case occurs conditionally|

---

### Use Case Diagrams

![Use Case Diagram](media/Use%20Case%20Diagram%20mob.png)  
![Use Case Diagram](media/Use%20Case%20Diagram1%20mob.png)  
![Use Case Diagram](media/Use%20Case%20Diagram2%20mob.png)

---

## 🏗 Class Diagram


![Use Case Diagram](media/telehealth_class_diagram.png)
### Entity Descriptions

#### Patient

- **Attributes:** patientId, name, dateOfBirth, gender, contactInfo
    
- **Methods:** getPatientInfo(), updateContactInfo()
    
- **Relationships:** Multiple Encounters, Observations, ServiceRequests
    

#### CHW

- **Attributes:** chwId, name, location, credentials
    
- **Methods:** requestConsultation(), recordVitals(), sendMessage()
    
- **Relationships:** Creates ServiceRequests, Initiates Encounters, Sends Communications
    

#### Doctor

- **Attributes:** doctorId, name, specialization, hospitalId
    
- **Methods:** acceptConsultation(), reviewVitals(), createServiceRequest()
    
- **Relationships:** Accepts consultations, participates in Encounters, issues ServiceRequests
    

#### ServiceRequest

- **Attributes:** requestId, patientId, requesterId, status, priority, createdAt
    
- **Methods:** createRequest(), updateStatus()
    
- **Relationships:** Belongs to Patient, created by CHW/Doctor
    

#### Encounter

- **Attributes:** encounterId, patientId, chwId, doctorId, startTime, endTime, status
    
- **Methods:** startEncounter(), completeEncounter()
    
- **Relationships:** Multiple Observations & Communications
    

#### Observation

- **Attributes:** observationId, encounterId, patientId, type, value, unit, timestamp
    
- **Methods:** recordObservation(), getObservations()
    
- **Relationships:** Belongs to Encounter & Patient
    

#### Communication

- **Attributes:** communicationId, encounterId, senderId, recipientId, message, timestamp, messageType
    
- **Methods:** sendMessage(), getMessageHistory()
    
- **Relationships:** Belongs to Encounter
    

---

## ⚙ Functional Requirements Specification (FRS)

### 4.1 User Management & Authentication

|ID|Requirement|Priority|Acceptance Criteria|
|---|---|---|---|
|FR-001|CHW login via phone + OTP|High|Login within 30s after OTP|
|FR-002|Doctor login via SMART-on-FHIR OAuth2|High|OAuth2 login redirects to dashboard|
|FR-003|Store & identify user roles|High|Correct UI & permissions|
|FR-004|Logout after inactivity/manual|Medium|Session ends after 15 min|

### 4.2 Patient Management

|ID|Requirement|Priority|Acceptance Criteria|
|---|---|---|---|
|FR-010|CHW creates patient offline|High|Stored locally|
|FR-011|Assign unique local patient ID|High|UUID assigned|
|FR-012|Sync patients to FHIR server|High|Appears on clinician UI|
|FR-013|Search patients offline & online|High|Matches displayed instantly|

### 4.3 Observations & Vitals Capture

|ID|Requirement|Priority|Acceptance Criteria|
|---|---|---|---|
|FR-020|Record vitals: Temp, BP, HR, RR|High|Saved locally as draft/final|
|FR-021|Validate input ranges|High|Out-of-range shows error|
|FR-022|Map to FHIR Observation|High|JSON matches FHIR spec|
|FR-023|Add symptoms|Medium|Stored as FHIR Observation|

### 4.4 Consultation Request

|ID|Requirement|Priority|Acceptance Criteria|
|---|---|---|---|
|FR-030|Initiate consultation|High|Request created when tapped|
|FR-031|Create FHIR CommunicationRequest|High|Includes patient, requester, priority|
|FR-032|Doctor receives request|High|Appears on dashboard within 10s|
|FR-033|CHW sees request status|High|UI updates automatically|

### 4.5 Teleconsultation

|ID|Requirement|Priority|Acceptance Criteria|
|---|---|---|---|
|FR-040|Real-time video|High|Connects on 3G|
|FR-041|Use WebRTC/Twilio|High|Peer-to-peer established|
|FR-042|Real-time text chat|Medium|Messages visible instantly|
|FR-043|Chat stored as FHIR Communication|Medium|History appears in session summary|
|FR-044|Video attached to Encounter|High|Status = in-progress during call|

### 4.6 Clinician Actions

|ID|Requirement|Priority|Acceptance Criteria|
|---|---|---|---|
|FR-050|Accept/decline consultation|High|Accept starts session|
|FR-051|Create/update Encounter|High|Status: arrived → in-progress → finished|
|FR-052|Enter notes & diagnosis|Medium|Stored in Encounter.note|
|FR-053|Create ServiceRequest (labs/referrals)|Medium|Saved as FHIR resource|
|FR-054|Issue MedicationRequest|Medium|Delivered to CHW|

### 4.7 Offline Data Handling

|ID|Requirement|Priority|Acceptance Criteria|
|---|---|---|---|
|FR-060|Full offline app functionality|High|Core features work offline|
|FR-061|Encrypt local data|High|Local DB secured|
|FR-062|Queue outgoing FHIR resources|High|Queue visible until synced|

### 4.8 Synchronization

|ID|Requirement|Priority|Acceptance Criteria|
|---|---|---|---|
|FR-070|Sync patients, observations, requests|High|Data appears after reconnection|
|FR-071|Conflict resolution|Medium|Last-write-wins, no duplicates|
|FR-072|Auto-sync every 30s|Medium|Background sync works|

### 4.9 Notifications

|ID|Requirement|Priority|Acceptance Criteria|
|---|---|---|---|
|FR-080|Doctor notified of new request|High|Within 5s|
|FR-081|CHW notified of acceptance/decline|Medium|Shown locally|

### 4.10 Audit & Security

|ID|Requirement|Priority|Acceptance Criteria|
|---|---|---|---|
|FR-090|Log all patient data access|High|Audit entry generated|
|FR-091|HTTPS/TLS 1.2+|High|Secure handshake confirmed|
|FR-092|Local AES-256 encryption|High|DB unreadable externally|
|FR-093|Expired sessions/QR codes auto-expire|Medium|Expired after 2 min|

---

## ⚡ Non-Functional Requirements

|Category|Description|
|---|---|
|Security|HTTPS, tokens, PHI protection|
|Performance|FHIR sync < 3s|
|Usability|Optimized for rural CHWs|
|Reliability|Auto-sync on reconnection|
|Compliance|FHIR R4 minimum implementation|

---

##  🏗 System Architecture & Data Flow

This section provides a technical overview of the system architecture and data flows, represented using **Data Flow Diagrams (DFDs)**.

### 5.1 DFD Level 0: Context Diagram
The **Level 0 DFD** illustrates the system boundary and its interactions with external entities. The **Telehealth System** acts as a unified process handling all operations, including consultation requests, live sessions, and clinical data management.

#### Core System Components
| Component | Function |
|-----------|---------|
| **API Gateway** | Entry point for all external requests from CHWs, Doctors, and Patients. |
| **Authentication & Access Control** | Secures the system using tokens (OAuth/JWT) and role-based access. |
| **FHIR Store** | Standardized repository for clinical data: Patient, Observation, Encounter, Communication, ServiceRequest. |
| **WebRTC / Video Signaling** | Enables real-time video and chat communication for consultations. |

#### External Actors and Interactions
| Actor | Role & Key Interactions |
|-------|------------------------|
| **Community Health Worker (CHW)** | Initiates consultations via ServiceRequest, sends patient data (Observation, Patient). |
| **Doctor (District Hospital)** | Accepts and joins consultations (CommunicationRequest/Encounter); receives push notifications. |
| **Auth Service (OAuth/JWT)** | Validates user tokens to ensure secure access. |
| **Notification Service (Push)** | Sends real-time alerts for new consultation requests and session updates. |
| **Public Health / Reporting** | Receives aggregated FHIR Bundles (Encounter, Observation) for monitoring and analytics. |

![Use Case Diagram](media/telehealth_architecture_diagram.png)

### 5.2 DFD Level 1: Decomposition Diagram

The **Level 1 DFD** decomposes the Telehealth System into internal processes, detailing the flow of data between them and the **FHIR Data Store**.

#### Primary Internal Processes

|Process ID|Process Name|Description|
|---|---|---|
|**1.0**|Auth & Access Control|Manages user login, token generation, session validation, and role-based access.|
|**2.0**|Consultation Management|Handles the lifecycle of consultations, including ServiceRequests, scheduling, and Encounters.|
|**3.0**|Real-Time Communication & Signaling|Manages WebRTC signaling, session creation, and chat message recording as Communication resources.|
|**4.0**|Clinical Data Capture|Processes patient vitals, images, and media from CHWs as FHIR Observation resources.|
|**5.0**|FHIR Data Store|Central repository for all standardized clinical data (Patient, Encounter, Observation, Communication, ServiceRequest, Task).|
|**6.0**|Sync & Offline Queue|Stores offline data securely and synchronizes with the server when connectivity is restored.|
|**7.0**|Reporting & Audit|Aggregates clinical data into FHIR Bundles for reporting and submission to public health authorities.|

#### Key Workflow: Consultation & Follow-up

1. **Appointment Booking**: CHW initiates a consultation request (ServiceRequest).
    
2. **Teleconsultation**: Doctor accepts the request; live session occurs via Real-Time Communication. Vitals and media are streamed and logged in real time.
    
3. **Prescriptions & Follow-up**: Doctor issues prescriptions (ServiceRequest/Prescription) and assigns follow-up tasks (Task).
    
4. **Data Persistence**: All clinical data is stored in the **FHIR Data Store**.
    
5. **External Integration**: Interfaces with labs, pharmacies, and Hospital EHRs for results and fulfillment.
    
![Use Case Diagram](media/dfd_level_1.jpeg)


## 🎨 UI Design

The following are sample screens from the **Telehealth & Remote Consultation Hub** application. Each screen highlights core functionalities and demonstrates the user interface design direction.

<div style="display: flex; flex-wrap: wrap; gap: 20px; justify-content: center;">

  <div style="flex: 1 1 45%; text-align: center;">
    <img src="media/telehealth_ui_1.png" alt="Telehealth UI 1" style="width:100%; border-radius: 8px;"/>
    <p>Screen 1</p>
  </div>

  <div style="flex: 1 1 45%; text-align: center;">
    <img src="media/telehealth_ui_2.png" alt="Telehealth UI 2" style="width:100%; border-radius: 8px;"/>
    <p>Screen 2</p>
  </div>

  <div style="flex: 1 1 45%; text-align: center;">
    <img src="media/telehealth_ui_3.png" alt="Telehealth UI 3" style="width:100%; border-radius: 8px;"/>
    <p>Screen 3</p>
  </div>

  <div style="flex: 1 1 45%; text-align: center;">
    <img src="media/telehealth_ui_4.png" alt="Telehealth UI 4" style="width:100%; border-radius: 8px;"/>
    <p>Screen 4</p>
  </div>

  <div style="flex: 1 1 45%; text-align: center;">
    <img src="media/telehealth_ui_5.png" alt="Telehealth UI 5" style="width:100%; border-radius: 8px;"/>
    <p>Screen 5</p>
  </div>

  <div style="flex: 1 1 45%; text-align: center;">
    <img src="media/telehealth_ui_6.png" alt="Telehealth UI 6" style="width:100%; border-radius: 8px;"/>
    <p>Screen 6</p>
  </div>

  <div style="flex: 1 1 45%; text-align: center;">
    <img src="media/telehealth_ui_7.png" alt="Telehealth UI 7" style="width:100%; border-radius: 8px;"/>
    <p>Screen 7</p>
  </div>

  <div style="flex: 1 1 45%; text-align: center;">
    <img src="media/telehealth_ui_8.png" alt="Telehealth UI 8" style="width:100%; border-radius: 8px;"/>
    <p>Screen 8</p>
  </div>

  <div style="flex: 1 1 45%; text-align: center;">
    <img src="media/telehealth_ui_9.png" alt="Telehealth UI 9" style="width:100%; border-radius: 8px;"/>
    <p>Screen 9</p>
  </div>

  <div style="flex: 1 1 45%; text-align: center;">
    <img src="media/telehealth_ui_10.png" alt="Telehealth UI 10" style="width:100%; border-radius: 8px;"/>
    <p>Screen 10</p>
  </div>

</div>


