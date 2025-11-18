

# **Functional Requirements Specification (FRS)**

*Project: Telehealth & Remote Consultation Hub*


---

# **4. Functional Requirements**

Each requirement is grouped by module and presented in Markdown table format.

---

## ***4.1 User Management & Authentication***

| **ID**     | **Requirement Description**                                            | **Priority** | **Acceptance Criteria**                                             |
| ---------- | ---------------------------------------------------------------------- | ------------ | ------------------------------------------------------------------- |
| **FR-001** | System shall allow CHWs to log in using phone number + OTP.            | High         | CHW enters phone number → receives OTP → logs in within 30 seconds. |
| **FR-002** | System shall allow Doctors to authenticate using SMART-on-FHIR OAuth2. | High         | Doctor logs in via OAuth2 provider and is redirected to dashboard.  |
| **FR-003** | System shall store and identify user roles (CHW or Doctor).            | High         | Correct UI and permissions appear based on role.                    |
| **FR-004** | System shall log out users manually or after inactivity.               | Medium       | Session ends after 15 minutes of inactivity.                        |

---

## ***4.2 Patient Management***

| **ID**     | **Requirement Description**                                         | **Priority** | **Acceptance Criteria**                             |
| ---------- | ------------------------------------------------------------------- | ------------ | --------------------------------------------------- |
| **FR-010** | CHW shall create new patient profiles offline.                      | High         | CHW enters patient details → stored locally.        |
| **FR-011** | System shall assign a unique local patient ID when offline.         | High         | New patient receives a UUID.                        |
| **FR-012** | System shall sync patients to the FHIR server as Patient resources. | High         | Patient appears on clinician UI after reconnection. |
| **FR-013** | CHW shall be able to search for existing patients offline & online. | High         | Search returns matching patients instantly.         |

---

## ***4.3 Observations & Vitals Capture***

| **ID**     | **Requirement Description**                                             | **Priority** | **Acceptance Criteria**                                             |
| ---------- | ----------------------------------------------------------------------- | ------------ | ------------------------------------------------------------------- |
| **FR-020** | CHW shall record vitals: temperature, BP, heart rate, respiratory rate. | High         | Vitals form saves locally as draft and final.                       |
| **FR-021** | System shall validate input ranges (temperature 30–45°C).               | High         | Out-of-range inputs show error.                                     |
| **FR-022** | Each vitals entry shall map to a FHIR Observation.                      | High         | Observation JSON matches FHIR spec.                                 |
| **FR-023** | CHW shall add symptoms (cough, fever, headache, etc.).                  | Medium       | Symptoms stored as coded FHIR Observation or QuestionnaireResponse. |

---

## ***4.4 Consultation Request (Communication Request)***

| **ID**     | **Requirement Description**                                       | **Priority** | **Acceptance Criteria**                                   |
| ---------- | ----------------------------------------------------------------- | ------------ | --------------------------------------------------------- |
| **FR-030** | CHW can initiate a consultation request for a patient.            | High         | User taps “Request Consultation” → request created.       |
| **FR-031** | System shall create a FHIR CommunicationRequest resource.         | High         | Resource includes patient reference, requester, priority. |
| **FR-032** | Doctor shall receive the consultation request.                    | High         | Request appears on clinician dashboard within 10s.        |
| **FR-033** | CHW shall see request status (Sent, Pending, Accepted, Declined). | High         | UI updates automatically.                                 |

---

## ***4.5 Teleconsultation (Video + Chat)***

| **ID**     | **Requirement Description**                                        | **Priority** | **Acceptance Criteria**                       |
| ---------- | ------------------------------------------------------------------ | ------------ | --------------------------------------------- |
| **FR-040** | System shall support real-time video calls between CHW and Doctor. | High         | Video connects successfully on 3G.            |
| **FR-041** | System shall use WebRTC or Twilio for video communication.         | High         | Peer-to-peer connection established.          |
| **FR-042** | System shall support real-time text chat.                          | Medium       | Messages appear instantly for both users.     |
| **FR-043** | Chat messages shall be stored as FHIR Communication resources.     | Medium       | Chat history shown in session summary.        |
| **FR-044** | Video session shall attach to an active Encounter.                 | High         | Encounter status = “in-progress” during call. |

---

## ***4.6 Clinician Actions (Encounter, Service Request, Notes)***

| **ID**     | **Requirement Description**                                   | **Priority** | **Acceptance Criteria**                                |
| ---------- | ------------------------------------------------------------- | ------------ | ------------------------------------------------------ |
| **FR-050** | Doctor shall accept or decline consultation requests.         | High         | Tapping “Accept” starts teleconsultation.              |
| **FR-051** | System shall create/update an Encounter for the consultation. | High         | Encounter moves from arrived → in-progress → finished. |
| **FR-052** | Doctor shall enter notes and provisional diagnosis.           | Medium       | Notes stored in Encounter.note.                        |
| **FR-053** | Doctor shall create ServiceRequest (referral, labs).          | Medium       | FHIR resource saved on server.                         |
| **FR-054** | Doctor shall issue MedicationRequest.                         | Medium       | Prescription delivered to CHW after call.              |

---

## ***4.7 Offline Data Handling***

| **ID**     | **Requirement Description**                              | **Priority** | **Acceptance Criteria**                      |
| ---------- | -------------------------------------------------------- | ------------ | -------------------------------------------- |
| **FR-060** | CHW shall use the app fully offline.                     | High         | All core features function without internet. |
| **FR-061** | Offline data shall be stored in secure local storage.    | High         | Local DB is encrypted.                       |
| **FR-062** | System shall queue outgoing FHIR resources until online. | High         | Queue visible in app.                        |

---

## ***4.8 Synchronization***

| **ID**     | **Requirement Description**                                     | **Priority** | **Acceptance Criteria**                       |
| ---------- | --------------------------------------------------------------- | ------------ | --------------------------------------------- |
| **FR-070** | System shall sync patients, observations, and consult requests. | High         | Data appears on server after reconnection.    |
| **FR-071** | Conflicts resolved by timestamp (last-write-wins).              | Medium       | No duplicates or data loss.                   |
| **FR-072** | Sync shall run automatically every 30 seconds.                  | Medium       | Background sync functions without user input. |

---

## ***4.9 Notifications***

| **ID**     | **Requirement Description**                                     | **Priority** | **Acceptance Criteria**                  |
| ---------- | --------------------------------------------------------------- | ------------ | ---------------------------------------- |
| **FR-080** | Doctor shall receive push notification for new consult request. | High         | Notification delivered within 5 seconds. |
| **FR-081** | CHW shall receive notification when doctor accepts/declines.    | Medium       | Local notification shown.                |

---

## ***4.10 Audit & Security***

| **ID**     | **Requirement Description**                             | **Priority** | **Acceptance Criteria**             |
| ---------- | ------------------------------------------------------- | ------------ | ----------------------------------- |
| **FR-090** | System shall log every access to patient data.          | High         | Audit entry generated on view/edit. |
| **FR-091** | All data transmission shall use HTTPS/TLS 1.2+.         | High         | Secure handshake confirmed.         |
| **FR-092** | Local data shall be encrypted using AES-256.            | High         | DB unreadable outside app.          |
| **FR-093** | Expired consult sessions or QR codes shall auto-expire. | Medium       | Expired after 2 minutes.            |


