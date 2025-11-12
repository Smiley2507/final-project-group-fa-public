## Concept Note: Patient-Provider Secure Chat Application
---
### 1. Project Goal and Concept

The primary goal of this Android application is to establish a **secure, auditable, and context-aware messaging channel** between a patient and their assigned healthcare provider(s) or care team. Unlike standard messaging apps, every message exchanged will be securely stored and represented as a **FHIR `Communication` resource** on a central server, making the interaction part of the official, accessible electronic health record (EHR).

This project requires demonstrating secure authentication and the handling of near-real-time data exchange.

### 2. Core Functionality & Workflow

The application workflow centers on secure authentication, message exchange, and FHIR resource creation.

#### Phase 1: Authentication and Context Retrieval

1. **Secure Login (SMART on FHIR Mock):**
    
    - The user (simulated as either a **`Patient`** or a **`Practitioner`**) authenticates using a mock OAuth 2.0/SMART on FHIR flow. This process establishes the user's identity and grants the app specific permissions (scopes) to access and write FHIR data.
        
2. **Context Establishment (FHIR Read):**
    
    - Based on the authenticated user:
        
        - **Patient View:** The app reads the patient's record (`Patient` resource) and identifies linked providers (e.g., via `CareTeam` or searching for `Practitioner` resources associated with the patient).
            
        - **Practitioner View:** The app reads the practitioner's record (`Practitioner` resource) and retrieves a list of their assigned patients.
            
3. **Chat Session Initialization:**
    
    - The user selects a contact (e.g., a patient selects their doctor) to initiate a chat session.
        

#### Phase 2: Message Exchange and Real-Time Setup

1. **Real-time Infrastructure:**
    
    - Since FHIR servers typically use REST, a separate, intermediate layer is required for real-time chat. This layer could be simulated using:
        
        - **Polling:** The app polls the FHIR server for new `Communication` resources every few seconds (simple, but inefficient).
            
        - **WebSockets/Firebase Mock:** A more realistic approach uses a real-time service (like Firebase Realtime Database or a WebSockets server) to signal the arrival of a new message.
            
2. **Sending a Message:**
    
    - The user types a message and hits send.
        
    - The Android app **immediately** displays the message in the chat UI (optimistic update).
        
    - Simultaneously, the app constructs a new FHIR **`Communication`** resource containing:
        
        - The message content (in the `payload`).
            
        - The sender and recipient (`sender` and `recipient` fields, linked to the `Patient` and `Practitioner` resources).
            
        - The date/time (`sent` field).
            
    - The app uses an HTTP POST request to submit the new **`Communication`** resource to the FHIR server.
        
3. **Receiving a Message:**
    
    - The real-time infrastructure (or polling mechanism) alerts the app to a new message.
        
    - The app fetches the newest **`Communication`** resource from the server (HTTP GET).
        
    - The app parses the FHIR resource and updates the chat UI on the recipient's device.
        

### 3. Key FHIR Resources Utilized

|**FHIR Resource**|**Role in Project**|
|---|---|
|**`Communication`**|The central resource for storing every message. It ensures messages are traceable, auditable, and linked to the correct patient and provider.|
|**`Patient`**|Used to identify the patient sending or receiving the message.|
|**`Practitioner`**|Used to identify the healthcare provider sending or receiving the message.|
|**`CareTeam` (Optional)**|Can be used to list groups of providers available for communication.|
