# AIRJAM - Master Development Specification
## Offline Peer-to-Peer File Sharing System

**Version:** 1.0  
**Target Platforms:** Android (React Native + Kotlin), Windows (React + Tauri)  
**License:** MIT / Apache 2.0  
**Inspiration:** Apple AirDrop behavior + PairDrop architecture

---

## Table of Contents
1. [Project Vision](#1-project-vision)
2. [Non-Negotiable Principles](#2-non-negotiable-principles)
3. [Technology Stack](#3-technology-stack)
4. [System Architecture](#4-system-architecture)
5. [Discovery Protocol](#5-discovery-protocol)
6. [Connection & Transfer Protocol](#6-connection--transfer-protocol)
7. [Native Bridge Contract](#7-native-bridge-contract)
8. [UI/UX Specifications](#8-uiux-specifications)
9. [Platform-Specific Implementation](#9-platform-specific-implementation)
10. [Security & Privacy](#10-security--privacy)
11. [Testing Requirements](#11-testing-requirements)
12. [Development Workflow](#12-development-workflow)

---

## 1. Project Vision

### 1.1 What AIRJAM Is
AIRJAM is a **privacy-first, offline file-sharing system** that enables nearby devices to discover each other automatically, establish direct local connections, and transfer files quickly without internet access.

**Core Behavior Model:**
- Inspired by Apple AirDrop's seamless UX
- Architecture inspired by PairDrop's simplicity
- No ecosystem lock-in
- Cross-platform by design

### 1.2 Target User Experience Flow
```
1. User opens AIRJAM
2. Nearby devices appear automatically (3-5 seconds)
3. User selects target device
4. User selects file(s)
5. Recipient sees accept/decline prompt
6. Transfer begins immediately upon acceptance
```

**Critical UX Rules:**
- No setup screens
- No tutorials or onboarding
- No configuration wizards
- App feels like part of the OS, not a separate product

### 1.3 What AIRJAM Is NOT
- Not a cloud service
- Not a messaging app
- Not a file manager
- Not a social network
- Not a data harvesting tool

---

## 2. Non-Negotiable Principles

These principles **must** be followed at all times. Violation of any principle is grounds for rejecting the implementation.

### 2.1 Privacy Absolutes
- ✅ **No user accounts** - Anonymous operation only
- ✅ **No cloud services** - All transfers are peer-to-peer local
- ✅ **No analytics or telemetry** - Zero tracking, no crash reports sent externally
- ✅ **No ads** - Ever
- ✅ **No background data harvesting** - App only uses network when user-initiated
- ✅ **No hidden network calls** - All network activity is explicit and local
- ✅ **No unnecessary permissions** - Request only what's absolutely required

### 2.2 Design Absolutes
- ✅ **Obvious** - Function is immediately clear
- ✅ **Fast** - No artificial delays, spinners only when necessary
- ✅ **Quiet** - No pushy notifications, no gamification

### 2.3 Technical Absolutes
- ✅ **Offline-first** - Must work without internet
- ✅ **Direct connections** - No relay servers
- ✅ **Open source** - All code auditable
- ✅ **Standard protocols** - Use established networking standards

**Decision Filter:**
> "Does this feature add friction, complexity, or surveillance?"  
> If YES → Reject it.

---

## 3. Technology Stack

### 3.1 Platform Matrix

| Platform | UI Framework | Language | Native Layer | Runtime |
|----------|-------------|----------|--------------|---------|
| **Android** | React Native | TypeScript | Kotlin | Android SDK |
| **Windows** | React | TypeScript | Rust | Tauri |

### 3.2 Frontend Stack

#### Desktop (Windows)
- **Framework:** React 18+ (TypeScript)
- **Runtime:** Tauri v1.5+
- **Build Tool:** Vite
- **State Management:** React Context + Hooks (useState, useReducer, useContext)
- **Styling:** Tailwind CSS (utility-first)
- **Components:** Functional components only (no class components)

#### Mobile (Android)
- **Framework:** React Native 0.72+
- **Language:** TypeScript 5.0+
- **Navigation:** React Navigation
- **State Management:** React Context + Hooks
- **Styling:** StyleSheet API with theme tokens
- **Components:** Functional components only

**Shared Frontend Rules:**
- No class components (deprecated)
- Use hooks exclusively
- Functional programming style preferred
- Strict TypeScript mode enabled
- No `any` types (use `unknown` if needed)

### 3.3 Native Layer Stack

#### Android Native (Kotlin)
```
Required Modules:
├── BleDiscoveryModule.kt       // Bluetooth Low Energy scanning
├── WifiDirectModule.kt         // Wi-Fi Direct connection
├── FileTransferModule.kt       // File I/O and chunking
├── EncryptionModule.kt         // TLS/Encryption
├── PermissionModule.kt         // Runtime permissions
└── BackgroundServiceModule.kt  // Foreground service for receiving
```

**Android Dependencies:**
- Kotlin 1.9+
- Coroutines for async operations
- OkHttp for socket management
- AndroidX libraries
- Material Components (minimal)

#### Windows Native (Rust)
```
Required Modules:
├── ble_discovery.rs            // Bluetooth discovery (via btleplug)
├── socket_server.rs            // TCP socket server
├── file_transfer.rs            // File I/O and streaming
├── encryption.rs               // TLS via rustls
└── notification.rs             // System notifications
```

**Rust Dependencies:**
- Tauri v1.5+
- tokio (async runtime)
- btleplug (Bluetooth)
- rustls (TLS)
- serde (serialization)
- tokio-tungstenite (WebSocket for internal comms)

### 3.4 Architectural Hard Rule

> **"JavaScript renders state. Native code controls reality."**

**React / React Native Responsibilities:**
- UI rendering
- Application state management
- User interaction handling
- Error presentation
- Progress visualization

**Native Code Responsibilities:**
- Device discovery (BLE)
- Network connectivity (Wi-Fi Direct, TCP)
- File I/O
- Encryption
- Background services
- System integration

**Bridge Communication:**
- All native → JS communication via events
- All JS → native communication via async method calls
- Type-safe contracts enforced

---

## 4. System Architecture

### 4.1 High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                        AIRJAM APP                            │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────────┐   │
│  │           React / React Native (TypeScript)          │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────────────┐  │   │
│  │  │   UI     │  │  State   │  │  Event Handlers  │  │   │
│  │  │Components│  │Management│  │  (User Actions)  │  │   │
│  │  └──────────┘  └──────────┘  └──────────────────┘  │   │
│  └─────────────────────────────────────────────────────┘   │
│                          ▲  │                               │
│                          │  ▼                               │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Native Bridge (Events/Methods)          │   │
│  └─────────────────────────────────────────────────────┘   │
│                          ▲  │                               │
│                          │  ▼                               │
│  ┌─────────────────────────────────────────────────────┐   │
│  │           Native Layer (Kotlin / Rust)               │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────────────┐  │   │
│  │  │   BLE    │  │ Wi-Fi    │  │  File Transfer   │  │   │
│  │  │Discovery │  │ Direct   │  │  & Encryption    │  │   │
│  │  └──────────┘  └──────────┘  └──────────────────┘  │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
              ▲                           ▲
              │                           │
    ┌─────────┴──────────┐    ┌──────────┴─────────┐
    │  Bluetooth Layer   │    │   Network Layer    │
    │  (Device Discovery)│    │  (File Transfer)   │
    └────────────────────┘    └────────────────────┘
```

### 4.2 Component Hierarchy

```
App Root
├── DiscoveryProvider (Context)
│   └── Manages device list, discovery state
├── TransferProvider (Context)
│   └── Manages active transfers, queue
├── NotificationProvider (Context)
│   └── Manages system notifications
└── UI Components
    ├── DeviceList
    │   └── DeviceCard (per device)
    ├── FileSelector
    ├── TransferProgress
    ├── AcceptDialog
    └── SettingsPanel
```

### 4.3 State Management Architecture

**Global State Structure:**
```typescript
interface AppState {
  // Discovery State
  discovery: {
    isScanning: boolean;
    devices: Device[];
    lastScanTime: number;
  };
  
  // Transfer State
  transfers: {
    active: Transfer[];
    completed: Transfer[];
    failed: Transfer[];
  };
  
  // App State
  app: {
    deviceName: string;
    isReceivable: boolean;
    permissions: PermissionStatus;
  };
}
```

**State Update Flow:**
1. User action triggers JS function
2. JS calls native method via bridge
3. Native code performs action
4. Native emits event back to JS
5. JS updates React state
6. UI re-renders

---

## 5. Discovery Protocol

### 5.1 Discovery Method
**Primary:** Bluetooth Low Energy (BLE)  
**Fallback:** Local network mDNS (future enhancement)

### 5.2 BLE Service Specification

**Service UUID:** `0000FE9F-0000-1000-8000-00805F9B34FB` (Custom AIRJAM service)

**Advertising Data Structure:**
```
Byte Layout:
┌────────┬──────────────┬──────────┬────────────┬──────────────┐
│ Flags  │ Device Name  │  Device  │  Protocol  │   App Ver    │
│ (1B)   │  (up to 20B) │  Type    │  Version   │   (3B)       │
│        │              │  (1B)    │  (2B)      │              │
└────────┴──────────────┴──────────┴────────────┴──────────────┘

Device Type Enum:
0x01 = Android Phone
0x02 = Android Tablet
0x03 = Windows Desktop
0x04 = Windows Laptop

Protocol Version: 0x0100 (v1.0)
App Version: Major.Minor.Patch (e.g., 1.2.3)
```

**Device Name Rules:**
- Use system device name by default
- Sanitize to alphanumeric + spaces
- Max 20 characters
- User can customize in settings

### 5.3 Discovery Behavior

**Scanning Parameters:**
- Scan mode: Low latency (Android), Active (iOS future)
- Scan interval: Continuous while app in foreground
- Scan window: 100% duty cycle
- Filter: Only AIRJAM service UUID

**State Machine:**
```
IDLE → START_SCANNING → SCANNING → DEVICE_FOUND → [Add to list]
  ↑                                      ↓
  └──────────────── STOP_SCANNING ←──────┘
```

**Device List Management:**
- Devices appear within 3-5 seconds of entering range
- Devices auto-remove after 10 seconds without beacon
- RSSI (signal strength) continuously updated
- Sort by signal strength (strongest first)

**Advertising Behavior:**
- Start advertising immediately on app launch
- Continue advertising while app is open
- Stop advertising when app enters background (unless receiving)
- Advertise interval: 100ms (fast discovery)

### 5.4 Native Bridge Events

**JS → Native:**
```typescript
startDiscovery(): Promise<void>
stopDiscovery(): Promise<void>
```

**Native → JS:**
```typescript
onDeviceFound(device: Device): void
onDeviceLost(deviceId: string): void
onDiscoveryError(error: DiscoveryError): void
```

**Device Object:**
```typescript
interface Device {
  id: string;              // Unique device identifier
  name: string;            // Display name
  type: DeviceType;        // Phone, Tablet, Desktop, Laptop
  platform: 'android' | 'windows';
  rssi: number;            // Signal strength
  protocolVersion: string; // e.g., "1.0"
  appVersion: string;      // e.g., "1.2.3"
  lastSeen: number;        // Unix timestamp
}

enum DeviceType {
  PHONE = 'phone',
  TABLET = 'tablet',
  DESKTOP = 'desktop',
  LAPTOP = 'laptop'
}
```

---

## 6. Connection & Transfer Protocol

### 6.1 Connection Establishment

#### Phase 1: Handshake
```
Sender                          Receiver
  │                                │
  │  1. BLE: Request Connection    │
  ├───────────────────────────────>│
  │                                │
  │  2. BLE: Share IP + Port       │
  │<───────────────────────────────┤
  │                                │
  │  3. TCP: Establish Socket      │
  ├───────────────────────────────>│
  │                                │
  │  4. TLS: Handshake             │
  │<──────────────────────────────>│
  │                                │
  │  5. Exchange Device Info       │
  │<──────────────────────────────>│
  │                                │
```

**Android Connection:**
- Use Wi-Fi Direct for peer-to-peer connection
- Automatic group owner negotiation
- Establish TCP socket over Wi-Fi Direct interface
- Upgrade to TLS

**Windows Connection:**
- Use existing local network
- Open TCP server socket on random port (49152-65535)
- Share IP:Port via BLE
- Client connects, establish TLS

### 6.2 Transport Layer Protocol

**Socket Configuration:**
- Protocol: TCP
- Encryption: TLS 1.3
- Buffer size: 1 MB
- Keep-alive: Enabled
- Timeout: 30 seconds per chunk

**TLS Certificate Handling:**
- Self-signed certificates generated per device
- Certificate exchange during handshake
- Pin certificate for session duration
- No CA validation required (local network only)

### 6.3 Application Layer Protocol

**Message Format (JSON over TLS):**

All messages follow this structure:
```json
{
  "type": "MESSAGE_TYPE",
  "id": "unique_message_id",
  "timestamp": 1640000000000,
  "payload": {}
}
```

**Message Types:**

#### 1. Transfer Request (Sender → Receiver)
```json
{
  "type": "TRANSFER_REQUEST",
  "id": "req_abc123",
  "timestamp": 1640000000000,
  "payload": {
    "senderId": "device_uuid",
    "senderName": "John's Phone",
    "files": [
      {
        "name": "photo.jpg",
        "size": 2048576,
        "mimeType": "image/jpeg",
        "checksum": "sha256_hash"
      }
    ],
    "totalSize": 2048576,
    "fileCount": 1
  }
}
```

#### 2. Transfer Response (Receiver → Sender)
```json
{
  "type": "TRANSFER_RESPONSE",
  "id": "resp_abc123",
  "timestamp": 1640000000001,
  "payload": {
    "requestId": "req_abc123",
    "accepted": true,
    "reason": null  // "user_declined", "insufficient_storage", etc.
  }
}
```

#### 3. File Chunk (Sender → Receiver)
```json
{
  "type": "FILE_CHUNK",
  "id": "chunk_001",
  "timestamp": 1640000000002,
  "payload": {
    "fileIndex": 0,
    "chunkIndex": 0,
    "totalChunks": 3,
    "data": "base64_encoded_data",
    "checksum": "sha256_chunk_hash"
  }
}
```

#### 4. Chunk Acknowledgment (Receiver → Sender)
```json
{
  "type": "CHUNK_ACK",
  "id": "ack_001",
  "timestamp": 1640000000003,
  "payload": {
    "chunkId": "chunk_001",
    "status": "success"  // or "retry", "error"
  }
}
```

#### 5. Transfer Complete (Sender → Receiver)
```json
{
  "type": "TRANSFER_COMPLETE",
  "id": "complete_abc123",
  "timestamp": 1640000000010,
  "payload": {
    "requestId": "req_abc123",
    "status": "success",
    "filesTransferred": 1
  }
}
```

#### 6. Transfer Error (Either → Other)
```json
{
  "type": "TRANSFER_ERROR",
  "id": "error_abc123",
  "timestamp": 1640000000005,
  "payload": {
    "requestId": "req_abc123",
    "errorCode": "CONNECTION_LOST",
    "errorMessage": "Connection interrupted"
  }
}
```

### 6.4 File Transfer Mechanism

**Chunking Strategy:**
- Chunk size: 1 MB (1,048,576 bytes)
- Sequential transfer (one chunk at a time)
- Acknowledgment required before next chunk
- Resume support via chunk indexing

**Transfer Flow:**
```
1. Sender reads file in 1MB chunks
2. Sender encodes chunk to base64
3. Sender calculates chunk checksum
4. Sender sends FILE_CHUNK message
5. Receiver validates checksum
6. Receiver writes chunk to disk
7. Receiver sends CHUNK_ACK
8. Repeat until all chunks transferred
9. Sender sends TRANSFER_COMPLETE
10. Receiver verifies file integrity
```

**Metadata Preservation:**
```typescript
interface FileMetadata {
  name: string;           // Original filename
  size: number;           // Size in bytes
  mimeType: string;       // MIME type
  created: number;        // Creation timestamp
  modified: number;       // Last modified timestamp
  checksum: string;       // SHA-256 hash of entire file
  path?: string;          // Relative path for folder transfers
}
```

**Multiple File Handling:**
- Files transferred sequentially (one at a time)
- Maintain order from user selection
- Each file gets separate FILE_CHUNK sequence
- Overall progress calculated across all files

**Resume Logic:**
- If connection drops mid-transfer:
  - Receiver keeps partial chunks
  - Receiver notifies sender of last received chunk
  - Sender resumes from next chunk
- Resume timeout: 5 minutes
- After timeout, transfer marked as failed

### 6.5 Error Handling

**Error Categories:**
```typescript
enum TransferError {
  // Connection Errors
  CONNECTION_FAILED = 'connection_failed',
  CONNECTION_LOST = 'connection_lost',
  TIMEOUT = 'timeout',
  
  // Transfer Errors
  CHECKSUM_MISMATCH = 'checksum_mismatch',
  FILE_READ_ERROR = 'file_read_error',
  FILE_WRITE_ERROR = 'file_write_error',
  INSUFFICIENT_STORAGE = 'insufficient_storage',
  
  // User Actions
  USER_CANCELLED = 'user_cancelled',
  USER_DECLINED = 'user_declined',
  
  // System Errors
  PERMISSION_DENIED = 'permission_denied',
  UNKNOWN_ERROR = 'unknown_error'
}
```

**Error Handling Strategy:**
- All errors logged locally (no external reporting)
- User sees friendly error message
- Technical details available in debug mode
- Automatic retry for transient errors (max 3 attempts)
- User prompted for retry on permanent errors

---

## 7. Native Bridge Contract

### 7.1 Bridge Architecture

**Communication Flow:**
```
JavaScript Layer          Native Layer
     │                        │
     │   Method Call          │
     ├───────────────────────>│
     │                        │
     │   Promise Resolve      │
     │<───────────────────────┤
     │                        │
     │   Event Emission       │
     │<───────────────────────┤
     │                        │
```

### 7.2 Required Native Methods

All native modules **must** expose these methods:

#### Discovery Module
```typescript
interface DiscoveryModule {
  /**
   * Start BLE scanning for nearby devices
   */
  startDiscovery(): Promise<void>;
  
  /**
   * Stop BLE scanning
   */
  stopDiscovery(): Promise<void>;
  
  /**
   * Start BLE advertising (make device discoverable)
   */
  startAdvertising(deviceName: string): Promise<void>;
  
  /**
   * Stop BLE advertising
   */
  stopAdvertising(): Promise<void>;
  
  /**
   * Get current discovery state
   */
  getDiscoveryState(): Promise<DiscoveryState>;
}

interface DiscoveryState {
  isScanning: boolean;
  isAdvertising: boolean;
  devices: Device[];
}
```

#### Connection Module
```typescript
interface ConnectionModule {
  /**
   * Initiate connection to a device
   */
  connectToDevice(deviceId: string): Promise<ConnectionResult>;
  
  /**
   * Disconnect from device
   */
  disconnect(connectionId: string): Promise<void>;
  
  /**
   * Get active connections
   */
  getActiveConnections(): Promise<Connection[]>;
}

interface ConnectionResult {
  connectionId: string;
  deviceId: string;
  ipAddress: string;
  port: number;
}
```

#### Transfer Module
```typescript
interface TransferModule {
  /**
   * Send files to connected device
   */
  sendFiles(
    connectionId: string,
    filePaths: string[]
  ): Promise<TransferResult>;
  
  /**
   * Accept incoming transfer
   */
  acceptTransfer(transferId: string): Promise<void>;
  
  /**
   * Reject incoming transfer
   */
  rejectTransfer(transferId: string): Promise<void>;
  
  /**
   * Cancel ongoing transfer
   */
  cancelTransfer(transferId: string): Promise<void>;
  
  /**
   * Get transfer state
   */
  getTransferState(transferId: string): Promise<TransferState>;
}

enum TransferStatus {
  PENDING = 'pending',
  ACCEPTED = 'accepted',
  IN_PROGRESS = 'in_progress',
  PAUSED = 'paused',
  COMPLETED = 'completed',
  FAILED = 'failed',
  CANCELLED = 'cancelled'
}

interface TransferState {
  id: string;
  status: TransferStatus;
  progress: number;          // 0-100
  currentFile: string;
  filesCompleted: number;
  totalFiles: number;
  bytesTransferred: number;
  totalBytes: number;
  speed: number;             // bytes per second
}
```

#### File System Module
```typescript
interface FileSystemModule {
  /**
   * Get available storage space
   */
  getAvailableStorage(): Promise<number>;
  
  /**
   * Get file info
   */
  getFileInfo(path: string): Promise<FileInfo>;
  
  /**
   * Calculate file checksum
   */
  calculateChecksum(path: string): Promise<string>;
}

interface FileInfo {
  name: string;
  path: string;
  size: number;
  mimeType: string;
  created: number;
  modified: number;
}
```

#### Permission Module
```typescript
interface PermissionModule {
  /**
   * Check if permission is granted
   */
  checkPermission(permission: Permission): Promise<boolean>;
  
  /**
   * Request permission
   */
  requestPermission(permission: Permission): Promise<boolean>;
  
  /**
   * Get all permission statuses
   */
  getAllPermissions(): Promise<PermissionStatus>;
}

enum Permission {
  BLUETOOTH = 'bluetooth',
  LOCATION = 'location',
  STORAGE = 'storage',
  NOTIFICATIONS = 'notifications'
}

interface PermissionStatus {
  bluetooth: boolean;
  location: boolean;
  storage: boolean;
  notifications: boolean;
}
```

### 7.3 Required Native Events

Native code **must** emit these events to JavaScript:

#### Discovery Events
```typescript
// When a new device is discovered
onDeviceFound(device: Device): void

// When a device goes out of range
onDeviceLost(deviceId: string): void

// When discovery encounters an error
onDiscoveryError(error: DiscoveryError): void
```

#### Connection Events
```typescript
// When connection is established
onConnectionEstablished(connection: Connection): void

// When connection is lost
onConnectionLost(connectionId: string): void

// When connection fails
onConnectionFailed(deviceId: string, error: string): void
```

#### Transfer Events
```typescript
// When transfer request is received
onTransferRequest(request: TransferRequest): void

// When transfer progress updates
onTransferProgress(transferId: string, progress: TransferProgress): void

// When transfer completes
onTransferComplete(transferId: string): void

// When transfer fails
onTransferFailed(transferId: string, error: TransferError): void
```

---

## 8. UI/UX Specifications

### 8.1 Design System

**Color Palette:**
```
Primary (Dark Green):
- bg-primary: #0A1F1A
- bg-primary-light: #0F2A23
- bg-primary-dark: #050F0D

Accent (Bright Green):
- accent-primary: #00FF88
- accent-hover: #00CC6E
- accent-pressed: #00AA5A

Neutrals:
- text-primary: #FFFFFF
- text-secondary: #B0B0B0
- text-disabled: #707070
- border: #2A3A35
- overlay: rgba(0, 0, 0, 0.7)

Status Colors:
- success: #00FF88
- error: #FF4444
- warning: #FFAA00
- info: #4488FF
```

**Typography:**
```
Font Family: System default (-apple-system, Segoe UI, Roboto)

Sizes:
- heading-1: 32px, bold
- heading-2: 24px, semibold
- heading-3: 20px, semibold
- body: 16px, regular
- caption: 14px, regular
- small: 12px, regular
```

**Spacing Scale:**
```
xs: 4px
sm: 8px
md: 16px
lg: 24px
xl: 32px
2xl: 48px
```

**Border Radius:**
```
sm: 4px
md: 8px
lg: 12px
full: 9999px
```

### 8.2 Screen Layouts

#### Main Screen (Device Discovery)
```
┌───────────────────────────────────────────────┐
│  AIRJAM                        [⚙ Settings]   │
├───────────────────────────────────────────────┤
│                                               │
│  Nearby Devices                               │
│                                               │
│  ┌─────────────────────────────────────────┐ │
│  │ 📱 John's Phone                         │ │
│  │ Android • Online                        │ │
│  │ ●●● Strong Signal                       │ │
│  └─────────────────────────────────────────┘ │
│                                               │
│  ┌─────────────────────────────────────────┐ │
│  │ 💻 Sarah's Laptop                       │ │
│  │ Windows • Online                        │ │
│  │ ●●○ Medium Signal                       │ │
│  └─────────────────────────────────────────┘ │
│                                               │
│  ┌─────────────────────────────────────────┐ │
│  │ 📱 Mike's Tablet                        │ │
│  │ Android • Online                        │ │
│  │ ●○○ Weak Signal                         │ │
│  └─────────────────────────────────────────┘ │
│                                               │
│  [No devices? Make sure Bluetooth is on]     │
│                                               │
└───────────────────────────────────────────────┘
```

**Interaction:**
- Tap device → File picker opens
- Devices update in real-time
- Pull to refresh (mobile) / Auto-refresh (desktop)

#### File Picker (After selecting device)
```
┌───────────────────────────────────────────────┐
│  [←] Send to John's Phone                     │
├───────────────────────────────────────────────┤
│                                               │
│  Select Files                                 │
│                                               │
│  [📁 Browse Files] [📷 Photos] [📄 Documents]│
│                                               │
│  Selected: 3 files (12.5 MB)                  │
│                                               │
│  ┌──────┐  ┌──────┐  ┌──────┐                │
│  │ 🖼    │  │ 🖼    │  │ 📄   │                │
│  │photo │  │image │  │doc.  │                │
│  │.jpg  │  │.png  │  │pdf   │                │
│  │[×]   │  │[×]   │  │[×]   │                │
│  └──────┘  └──────┘  └──────┘                │
│                                               │
│  ┌─────────────────────────────────────────┐ │
│  │         [Send Files]                    │ │
│  └─────────────────────────────────────────┘ │
│                                               │
└───────────────────────────────────────────────┘
```

#### Transfer Progress (Sender)
```
┌───────────────────────────────────────────────┐
│  [←] Sending to John's Phone                  │
├───────────────────────────────────────────────┤
│                                               │
│           [●●●●●●●●●○] 87%                   │
│                                               │
│  Sending photo.jpg (2 of 3)                   │
│  5.2 MB/s                                     │
│                                               │
│  [Cancel Transfer]                            │
│                                               │
└───────────────────────────────────────────────┘
```

#### Accept Dialog (Receiver)
```
┌───────────────────────────────────────────────┐
│             Incoming Files                    │
├───────────────────────────────────────────────┤
│                                               │
│  John's Phone wants to send you:              │
│                                               │
│  • 3 files                                    │
│  • 12.5 MB total                              │
│                                               │
│  ┌──────┐  ┌──────┐  ┌──────┐                │
│  │ 🖼    │  │ 🖼    │  │ 📄   │                │
│  │photo │  │image │  │doc.  │                │
│  └──────┘  └──────┘  └──────┘                │
│                                               │
│  ┌─────────────┐  ┌─────────────┐            │
│  │   Decline   │  │   Accept    │            │
│  └─────────────┘  └─────────────┘            │
│                                               │
└───────────────────────────────────────────────┘
```

#### Transfer Progress (Receiver)
```
┌───────────────────────────────────────────────┐
│  [←] Receiving from John's Phone              │
├───────────────────────────────────────────────┤
│                                               │
│           [●●●●●●●●●○] 87%                   │
│                                               │
│  Receiving photo.jpg (2 of 3)                 │
│  5.2 MB/s                                     │
│                                               │
│  Saving to: Pictures/                         │
│                                               │
└───────────────────────────────────────────────┘
```

#### Settings Screen
```
┌───────────────────────────────────────────────┐
│  [←] Settings                                 │
├───────────────────────────────────────────────┤
│                                               │
│  Device Name                                  │
│  ┌─────────────────────────────────────────┐ │
│  │ John's Phone                            │ │
│  └─────────────────────────────────────────┘ │
│                                               │
│  Discoverability                              │
│  [●] Make device discoverable                 │
│                                               │
│  Default Save Location                        │
│  Downloads/AIRJAM/                            │
│  [Change]                                     │
│                                               │
│  Permissions                                  │
│  [✓] Bluetooth                                │
│  [✓] Location                                 │
│  [✓] Storage                                  │
│  [✓] Notifications                            │
│                                               │
│  About                                        │
│  Version 1.0.0                                │
│  Open Source (MIT)                            │
│  [View on GitHub]                             │
│                                               │
└───────────────────────────────────────────────┘
```

### 8.3 Component Specifications

#### DeviceCard Component
```typescript
interface DeviceCardProps {
  device: Device;
  onTap: (device: Device) => void;
}

// Visual States:
// - Default: Neutral background
// - Hover: Slight highlight
// - Active: Accent border
// - Disabled: Greyed out
```

**Design:**
- Icon based on device type (phone/tablet/desktop/laptop)
- Device name (bold, 18px)
- Platform + Status (secondary text, 14px)
- Signal strength indicator (3 dots)
- Tap animation: Scale 0.95 on press

#### FilePreview Component
```typescript
interface FilePreviewProps {
  file: FileMetadata;
  showRemove?: boolean;
  onRemove?: () => void;
}

// Visual:
// - Thumbnail for images
// - Icon for other file types
// - File name below
// - Remove button (X) if showRemove=true
```

#### ProgressBar Component
```typescript
interface ProgressBarProps {
  progress: number;  // 0-100
  status: 'active' | 'paused' | 'error';
}

// Visual:
// - Smooth animation
// - Accent color when active
// - Gray when paused
// - Red when error
```

### 8.4 Interaction Patterns

**Loading States:**
- Skeleton screens for device list
- Shimmer effect while loading
- No spinners unless operation > 3 seconds

**Error States:**
- Inline error messages (red text)
- Retry button when applicable
- Dismissible alerts

**Empty States:**
- "No devices nearby" with helpful tips
- "Make sure Bluetooth is turned on"
- "Pull to refresh" hint

**Animations:**
- Fade in/out: 200ms
- Slide transitions: 300ms
- Scale on tap: 100ms
- Ease-in-out timing function

---

## 9. Platform-Specific Implementation

### 9.1 Android (React Native + Kotlin)

#### Project Structure
```
android/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/airjam/
│           │   ├── modules/
│           │   │   ├── BleDiscoveryModule.kt
│           │   │   ├── WifiDirectModule.kt
│           │   │   ├── FileTransferModule.kt
│           │   │   ├── EncryptionModule.kt
│           │   │   └── PermissionModule.kt
│           │   ├── services/
│           │   │   └── TransferBackgroundService.kt
│           │   ├── utils/
│           │   │   ├── BleAdvertiser.kt
│           │   │   ├── BleScanner.kt
│           │   │   └── FileHelper.kt
│           │   └── MainApplication.kt
│           ├── res/
│           └── AndroidManifest.xml
└── build.gradle
```

#### Required Android Permissions (AndroidManifest.xml)
```xml
<!-- Bluetooth -->
<uses-permission android:name="android.permission.BLUETOOTH" />
<uses-permission android:name="android.permission.BLUETOOTH_ADMIN" />
<uses-permission android:name="android.permission.BLUETOOTH_SCAN" />
<uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />
<uses-permission android:name="android.permission.BLUETOOTH_ADVERTISE" />

<!-- Location (required for BLE on Android) -->
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />

<!-- Wi-Fi Direct -->
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
<uses-permission android:name="android.permission.CHANGE_WIFI_STATE" />
<uses-permission android:name="android.permission.CHANGE_NETWORK_STATE" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.NEARBY_WIFI_DEVICES" />

<!-- Storage -->
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.READ_MEDIA_VIDEO" />
<uses-permission android:name="android.permission.READ_MEDIA_AUDIO" />

<!-- Notifications -->
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

<!-- Foreground Service -->
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
```

#### BLE Discovery Module (Kotlin)
```kotlin
// BleDiscoveryModule.kt
package com.airjam.modules

import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.os.ParcelUuid
import com.facebook.react.bridge.*
import com.facebook.react.modules.core.DeviceEventManagerModule
import java.util.*

class BleDiscoveryModule(reactContext: ReactApplicationContext) : 
    ReactContextBaseJavaModule(reactContext) {
    
    private val bluetoothManager: BluetoothManager = 
        reactContext.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    
    private val bluetoothAdapter: BluetoothAdapter = bluetoothManager.adapter
    private val bleScanner: BluetoothLeScanner = bluetoothAdapter.bluetoothLeScanner
    private val bleAdvertiser: BluetoothLeAdvertiser = bluetoothAdapter.bluetoothLeAdvertiser
    
    companion object {
        private val SERVICE_UUID = UUID.fromString("0000FE9F-0000-1000-8000-00805F9B34FB")
        private const val DEVICE_TIMEOUT_MS = 10000L
    }
    
    private val discoveredDevices = mutableMapOf<String, DiscoveredDevice>()
    private var scanCallback: ScanCallback? = null
    private var advertiseCallback: AdvertiseCallback? = null
    
    override fun getName(): String = "BleDiscovery"
    
    @ReactMethod
    fun startDiscovery(promise: Promise) {
        try {
            if (scanCallback != null) {
                promise.reject("ALREADY_SCANNING", "Discovery already in progress")
                return
            }
            
            val scanSettings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
                .setMatchMode(ScanSettings.MATCH_MODE_AGGRESSIVE)
                .build()
            
            val scanFilter = ScanFilter.Builder()
                .setServiceUuid(ParcelUuid(SERVICE_UUID))
                .build()
            
            scanCallback = object : ScanCallback() {
                override fun onScanResult(callbackType: Int, result: ScanResult) {
                    handleScanResult(result)
                }
                
                override fun onBatchScanResults(results: MutableList<ScanResult>) {
                    results.forEach { handleScanResult(it) }
                }
                
                override fun onScanFailed(errorCode: Int) {
                    sendEvent("onDiscoveryError", Arguments.createMap().apply {
                        putString("error", "SCAN_FAILED")
                        putInt("code", errorCode)
                    })
                }
            }
            
            bleScanner.startScan(listOf(scanFilter), scanSettings, scanCallback)
            promise.resolve(null)
            
        } catch (e: Exception) {
            promise.reject("START_DISCOVERY_FAILED", e.message)
        }
    }
    
    @ReactMethod
    fun stopDiscovery(promise: Promise) {
        try {
            scanCallback?.let {
                bleScanner.stopScan(it)
                scanCallback = null
            }
            discoveredDevices.clear()
            promise.resolve(null)
        } catch (e: Exception) {
            promise.reject("STOP_DISCOVERY_FAILED", e.message)
        }
    }
    
    @ReactMethod
    fun startAdvertising(deviceName: String, promise: Promise) {
        try {
            if (advertiseCallback != null) {
                promise.reject("ALREADY_ADVERTISING", "Already advertising")
                return
            }
            
            val settings = AdvertiseSettings.Builder()
                .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
                .setConnectable(false)
                .setTimeout(0)
                .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
                .build()
            
            val deviceType = getDeviceType()
            val protocolVersion = "0100" // v1.0
            val appVersion = getAppVersion()
            
            val data = AdvertiseData.Builder()
                .setIncludeDeviceName(false)
                .addServiceUuid(ParcelUuid(SERVICE_UUID))
                .addServiceData(
                    ParcelUuid(SERVICE_UUID),
                    createAdvertisingData(deviceName, deviceType, protocolVersion, appVersion)
                )
                .build()
            
            advertiseCallback = object : AdvertiseCallback() {
                override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
                    // Advertising started successfully
                }
                
                override fun onStartFailure(errorCode: Int) {
                    sendEvent("onAdvertisingError", Arguments.createMap().apply {
                        putString("error", "ADVERTISE_FAILED")
                        putInt("code", errorCode)
                    })
                }
            }
            
            bleAdvertiser.startAdvertising(settings, data, advertiseCallback)
            promise.resolve(null)
            
        } catch (e: Exception) {
            promise.reject("START_ADVERTISING_FAILED", e.message)
        }
    }
    
    @ReactMethod
    fun stopAdvertising(promise: Promise) {
        try {
            advertiseCallback?.let {
                bleAdvertiser.stopAdvertising(it)
                advertiseCallback = null
            }
            promise.resolve(null)
        } catch (e: Exception) {
            promise.reject("STOP_ADVERTISING_FAILED", e.message)
        }
    }
    
    private fun handleScanResult(result: ScanResult) {
        val device = result.device
        val rssi = result.rssi
        val scanRecord = result.scanRecord ?: return
        
        val serviceData = scanRecord.getServiceData(ParcelUuid(SERVICE_UUID)) ?: return
        val deviceInfo = parseAdvertisingData(serviceData)
        
        val deviceId = device.address
        val now = System.currentTimeMillis()
        
        discoveredDevices[deviceId] = DiscoveredDevice(
            id = deviceId,
            name = deviceInfo.name,
            type = deviceInfo.type,
            platform = "android",
            rssi = rssi,
            protocolVersion = deviceInfo.protocolVersion,
            appVersion = deviceInfo.appVersion,
            lastSeen = now
        )
        
        sendEvent("onDeviceFound", Arguments.createMap().apply {
            putString("id", deviceId)
            putString("name", deviceInfo.name)
            putString("type", deviceInfo.type)
            putString("platform", "android")
            putInt("rssi", rssi)
            putString("protocolVersion", deviceInfo.protocolVersion)
            putString("appVersion", deviceInfo.appVersion)
            putDouble("lastSeen", now.toDouble())
        })
        
        // Remove stale devices
        removeStaleDevices()
    }
    
    private fun removeStaleDevices() {
        val now = System.currentTimeMillis()
        val staleDevices = discoveredDevices.filter { 
            now - it.value.lastSeen > DEVICE_TIMEOUT_MS 
        }
        
        staleDevices.forEach { (deviceId, _) ->
            discoveredDevices.remove(deviceId)
            sendEvent("onDeviceLost", Arguments.createMap().apply {
                putString("deviceId", deviceId)
            })
        }
    }
    
    private fun createAdvertisingData(
        name: String, 
        type: String, 
        protocolVersion: String, 
        appVersion: String
    ): ByteArray {
        // Format: [type][protocol][appVersion][name]
        val typeBytes = type.toByteArray()
        val protocolBytes = protocolVersion.toByteArray()
        val appVersionBytes = appVersion.toByteArray()
        val nameBytes = name.toByteArray().take(20).toByteArray()
        
        return typeBytes + protocolBytes + appVersionBytes + nameBytes
    }
    
    private fun parseAdvertisingData(data: ByteArray): DeviceInfo {
        // Parse advertising data format
        val type = data[0].toChar().toString()
        val protocolVersion = String(data.sliceArray(1..4))
        val appVersion = String(data.sliceArray(5..7))
        val name = String(data.sliceArray(8 until data.size))
        
        return DeviceInfo(name, type, protocolVersion, appVersion)
    }
    
    private fun getDeviceType(): String {
        // Determine device type based on screen size and form factor
        return "phone" // Simplified for example
    }
    
    private fun getAppVersion(): String {
        return "100" // 1.0.0
    }
    
    private fun sendEvent(eventName: String, params: WritableMap) {
        reactApplicationContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit(eventName, params)
    }
    
    data class DiscoveredDevice(
        val id: String,
        val name: String,
        val type: String,
        val platform: String,
        val rssi: Int,
        val protocolVersion: String,
        val appVersion: String,
        val lastSeen: Long
    )
    
    data class DeviceInfo(
        val name: String,
        val type: String,
        val protocolVersion: String,
        val appVersion: String
    )
}
```

#### Wi-Fi Direct Module (Kotlin)
```kotlin
// WifiDirectModule.kt
package com.airjam.modules

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.p2p.*
import com.facebook.react.bridge.*
import java.net.InetSocketAddress

class WifiDirectModule(reactContext: ReactApplicationContext) : 
    ReactContextBaseJavaModule(reactContext) {
    
    private val manager: WifiP2pManager = 
        reactContext.getSystemService(Context.WIFI_P2P_SERVICE) as WifiP2pManager
    
    private val channel: WifiP2pManager.Channel = 
        manager.initialize(reactContext, reactContext.mainLooper, null)
    
    private var receiver: BroadcastReceiver? = null
    private var groupInfo: WifiP2pGroup? = null
    
    override fun getName(): String = "WifiDirect"
    
    @ReactMethod
    fun connectToDevice(deviceAddress: String, promise: Promise) {
        val config = WifiP2pConfig().apply {
            deviceAddress = deviceAddress
            wps.setup = WpsInfo.PBC
            groupOwnerIntent = 15 // High preference to be group owner
        }
        
        manager.connect(channel, config, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                requestConnectionInfo(promise)
            }
            
            override fun onFailure(reason: Int) {
                promise.reject("CONNECTION_FAILED", "Failed to connect: $reason")
            }
        })
    }
    
    @ReactMethod
    fun disconnect(promise: Promise) {
        manager.removeGroup(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                groupInfo = null
                promise.resolve(null)
            }
            
            override fun onFailure(reason: Int) {
                promise.reject("DISCONNECT_FAILED", "Failed to disconnect: $reason")
            }
        })
    }
    
    @ReactMethod
    fun getConnectionInfo(promise: Promise) {
        manager.requestConnectionInfo(channel) { info ->
            if (info.groupFormed) {
                val result = Arguments.createMap().apply {
                    putString("groupOwnerAddress", info.groupOwnerAddress.hostAddress)
                    putBoolean("isGroupOwner", info.isGroupOwner)
                }
                promise.resolve(result)
            } else {
                promise.reject("NOT_CONNECTED", "No Wi-Fi Direct group formed")
            }
        }
    }
    
    private fun requestConnectionInfo(promise: Promise) {
        manager.requestConnectionInfo(channel) { info ->
            if (info.groupFormed) {
                val result = Arguments.createMap().apply {
                    putString("groupOwnerAddress", info.groupOwnerAddress.hostAddress)
                    putBoolean("isGroupOwner", info.isGroupOwner)
                    putInt("port", 8888) // Default port
                }
                promise.resolve(result)
            } else {
                promise.reject("CONNECTION_INFO_UNAVAILABLE", "Group not formed")
            }
        }
    }
    
    @ReactMethod
    fun registerReceiver(promise: Promise) {
        val intentFilter = IntentFilter().apply {
            addAction(WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION)
            addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION)
            addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION)
            addAction(WifiP2pManager.WIFI_P2P_THIS_DEVICE_CHANGED_ACTION)
        }
        
        receiver = WifiDirectBroadcastReceiver(manager, channel, this)
        reactApplicationContext.registerReceiver(receiver, intentFilter)
        promise.resolve(null)
    }
    
    @ReactMethod
    fun unregisterReceiver(promise: Promise) {
        receiver?.let {
            reactApplicationContext.unregisterReceiver(it)
            receiver = null
        }
        promise.resolve(null)
    }
    
    class WifiDirectBroadcastReceiver(
        private val manager: WifiP2pManager,
        private val channel: WifiP2pManager.Channel,
        private val module: WifiDirectModule
    ) : BroadcastReceiver() {
        
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION -> {
                    // Connection state changed
                    manager.requestConnectionInfo(channel) { info ->
                        // Handle connection info
                    }
                }
            }
        }
    }
}
```

#### File Transfer Module (Kotlin)
```kotlin
// FileTransferModule.kt
package com.airjam.modules

import com.facebook.react.bridge.*
import kotlinx.coroutines.*
import java.io.*
import java.net.*
import javax.net.ssl.*
import java.security.*
import java.util.*

class FileTransferModule(reactContext: ReactApplicationContext) : 
    ReactContextBaseJavaModule(reactContext) {
    
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val activeTransfers = mutableMapOf<String, TransferSession>()
    
    companion object {
        private const val CHUNK_SIZE = 1048576 // 1 MB
        private const val PORT = 8888
    }
    
    override fun getName(): String = "FileTransfer"
    
    @ReactMethod
    fun sendFiles(
        hostAddress: String, 
        port: Int, 
        filePaths: ReadableArray, 
        promise: Promise
    ) {
        scope.launch {
            try {
                val transferId = UUID.randomUUID().toString()
                val files = mutableListOf<File>()
                
                for (i in 0 until filePaths.size()) {
                    files.add(File(filePaths.getString(i)))
                }
                
                val socket = createSecureSocket(hostAddress, port)
                val session = TransferSession(transferId, socket, files)
                activeTransfers[transferId] = session
                
                // Send transfer request
                sendTransferRequest(socket, files, transferId)
                
                // Wait for response
                val response = receiveResponse(socket)
                if (!response.getBoolean("accepted")) {
                    throw Exception("Transfer declined")
                }
                
                // Send files
                files.forEachIndexed { index, file ->
                    sendFile(socket, file, transferId, index, files.size)
                }
                
                // Send completion
                sendCompletion(socket, transferId)
                
                socket.close()
                activeTransfers.remove(transferId)
                
                promise.resolve(Arguments.createMap().apply {
                    putString("transferId", transferId)
                    putString("status", "completed")
                })
                
            } catch (e: Exception) {
                promise.reject("SEND_FAILED", e.message)
            }
        }
    }
    
    @ReactMethod
    fun startServer(promise: Promise) {
        scope.launch {
            try {
                val serverSocket = createSecureServerSocket(PORT)
                
                while (true) {
                    val client = serverSocket.accept() as SSLSocket
                    handleClient(client)
                }
                
            } catch (e: Exception) {
                promise.reject("SERVER_FAILED", e.message)
            }
        }
        promise.resolve(null)
    }
    
    @ReactMethod
    fun cancelTransfer(transferId: String, promise: Promise) {
        activeTransfers[transferId]?.let { session ->
            session.socket.close()
            activeTransfers.remove(transferId)
            promise.resolve(null)
        } ?: promise.reject("TRANSFER_NOT_FOUND", "Transfer ID not found")
    }
    
    private suspend fun sendFile(
        socket: SSLSocket,
        file: File,
        transferId: String,
        fileIndex: Int,
        totalFiles: Int
    ) = withContext(Dispatchers.IO) {
        val outputStream = socket.getOutputStream()
        val inputStream = file.inputStream()
        
        // Send file metadata
        val metadata = createFileMetadata(file, fileIndex, totalFiles)
        outputStream.write(metadata.toByteArray())
        outputStream.flush()
        
        // Send file in chunks
        val buffer = ByteArray(CHUNK_SIZE)
        var bytesRead: Int
        var chunkIndex = 0
        var totalBytesTransferred = 0L
        
        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
            val chunk = createChunk(buffer, bytesRead, chunkIndex++)
            outputStream.write(chunk)
            outputStream.flush()
            
            // Wait for acknowledgment
            val ack = receiveAck(socket)
            
            totalBytesTransferred += bytesRead
            
            // Emit progress event
            sendProgressEvent(transferId, fileIndex, totalFiles, 
                totalBytesTransferred, file.length())
        }
        
        inputStream.close()
    }
    
    private suspend fun handleClient(client: SSLSocket) = withContext(Dispatchers.IO) {
        try {
            val inputStream = client.getInputStream()
            
            // Receive transfer request
            val request = receiveMessage(inputStream)
            val transferId = request.getString("id")
            
            // Show accept dialog to user
            val accepted = showAcceptDialog(request)
            
            // Send response
            sendResponse(client, accepted)
            
            if (!accepted) {
                client.close()
                return@withContext
            }
            
            // Receive files
            receiveFiles(client, transferId)
            
            client.close()
            
        } catch (e: Exception) {
            client.close()
        }
    }
    
    private suspend fun receiveFiles(socket: SSLSocket, transferId: String) {
        val inputStream = socket.getInputStream()
        
        while (true) {
            val message = receiveMessage(inputStream)
            
            when (message.getString("type")) {
                "FILE_METADATA" -> {
                    val fileName = message.getString("fileName")
                    val fileSize = message.getInt("fileSize")
                    // Prepare to receive file
                }
                "FILE_CHUNK" -> {
                    val chunkData = message.getString("data")
                    // Write chunk to file
                    sendAck(socket)
                }
                "TRANSFER_COMPLETE" -> {
                    break
                }
            }
        }
    }
    
    private fun createSecureSocket(host: String, port: Int): SSLSocket {
        val context = SSLContext.getInstance("TLS")
        context.init(null, arrayOf(TrustAllCertificates()), SecureRandom())
        
        val factory = context.socketFactory
        return factory.createSocket(host, port) as SSLSocket
    }
    
    private fun createSecureServerSocket(port: Int): SSLServerSocket {
        val context = SSLContext.getInstance("TLS")
        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        
        // Generate self-signed certificate
        val keyStore = generateKeyStore()
        kmf.init(keyStore, "password".toCharArray())
        
        context.init(kmf.keyManagers, null, SecureRandom())
        
        val factory = context.serverSocketFactory
        return factory.createServerSocket(port) as SSLServerSocket
    }
    
    private fun generateKeyStore(): KeyStore {
        // Generate self-signed certificate
        // Implementation details omitted for brevity
        return KeyStore.getInstance(KeyStore.getDefaultType())
    }
    
    private fun sendProgressEvent(
        transferId: String,
        fileIndex: Int,
        totalFiles: Int,
        bytesTransferred: Long,
        totalBytes: Long
    ) {
        val progress = (bytesTransferred.toDouble() / totalBytes * 100).toInt()
        
        sendEvent("onTransferProgress", Arguments.createMap().apply {
            putString("transferId", transferId)
            putInt("progress", progress)
            putInt("fileIndex", fileIndex)
            putInt("totalFiles", totalFiles)
            putDouble("bytesTransferred", bytesTransferred.toDouble())
            putDouble("totalBytes", totalBytes.toDouble())
        })
    }
    
    private fun sendEvent(eventName: String, params: WritableMap) {
        reactApplicationContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit(eventName, params)
    }
    
    data class TransferSession(
        val id: String,
        val socket: SSLSocket,
        val files: List<File>
    )
    
    class TrustAllCertificates : X509TrustManager {
        override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
    }
}
```

### 9.2 Windows (React + Tauri + Rust)

#### Project Structure
```
windows/
├── src-tauri/
│   ├── src/
│   │   ├── main.rs
│   │   ├── modules/
│   │   │   ├── ble_discovery.rs
│   │   │   ├── socket_server.rs
│   │   │   ├── file_transfer.rs
│   │   │   └── encryption.rs
│   │   ├── utils/
│   │   │   ├── file_helper.rs
│   │   │   └── notification.rs
│   │   └── lib.rs
│   ├── Cargo.toml
│   └── tauri.conf.json
└── src/
    ├── components/
    ├── hooks/
    ├── services/
    └── App.tsx
```

#### Cargo.toml Dependencies
```toml
[dependencies]
tauri = { version = "1.5", features = ["shell-open"] }
serde = { version = "1.0", features = ["derive"] }
serde_json = "1.0"
tokio = { version = "1", features = ["full"] }
btleplug = "0.11"
rustls = "0.21"
tokio-tungstenite = "0.20"
uuid = { version = "1.0", features = ["v4"] }
base64 = "0.21"
sha2 = "0.10"
```

#### BLE Discovery Module (Rust)
```rust
// src-tauri/src/modules/ble_discovery.rs
use btleplug::api::{Central, CentralEvent, Manager as _, Peripheral, ScanFilter};
use btleplug::platform::{Adapter, Manager};
use std::sync::Arc;
use tokio::sync::Mutex;
use uuid::Uuid;

const SERVICE_UUID: Uuid = Uuid::from_u128(0x0000FE9F_0000_1000_8000_00805F9B34FB);

pub struct BleDiscovery {
    adapter: Arc<Mutex<Option<Adapter>>>,
    discovered_devices: Arc<Mutex<HashMap<String, Device>>>,
}

impl BleDiscovery {
    pub async fn new() -> Result<Self, Box<dyn std::error::Error>> {
        let manager = Manager::new().await?;
        let adapters = manager.adapters().await?;
        let adapter = adapters.into_iter().next()
            .ok_or("No Bluetooth adapter found")?;
        
        Ok(Self {
            adapter: Arc::new(Mutex::new(Some(adapter))),
            discovered_devices: Arc::new(Mutex::new(HashMap::new())),
        })
    }
    
    pub async fn start_discovery(&self) -> Result<(), Box<dyn std::error::Error>> {
        let adapter = self.adapter.lock().await;
        let adapter = adapter.as_ref().ok_or("Adapter not available")?;
        
        adapter.start_scan(ScanFilter {
            services: vec![SERVICE_UUID],
        }).await?;
        
        // Listen for events
        let mut events = adapter.events().await?;
        let devices = self.discovered_devices.clone();
        
        tokio::spawn(async move {
            while let Some(event) = events.next().await {
                match event {
                    CentralEvent::DeviceDiscovered(id) => {
                        // Handle device found
                        // Parse advertising data
                        // Add to discovered_devices
                        // Emit event to frontend
                    }
                    _ => {}
                }
            }
        });
        
        Ok(())
    }
    
    pub async fn stop_discovery(&self) -> Result<(), Box<dyn std::error::Error>> {
        let adapter = self.adapter.lock().await;
        if let Some(adapter) = adapter.as_ref() {
            adapter.stop_scan().await?;
        }
        
        let mut devices = self.discovered_devices.lock().await;
        devices.clear();
        
        Ok(())
    }
}

#[derive(serde::Serialize, Clone)]
pub struct Device {
    pub id: String,
    pub name: String,
    pub device_type: String,
    pub platform: String,
    pub rssi: i16,
    pub protocol_version: String,
    pub app_version: String,
    pub last_seen: u64,
}
```

#### Socket Server Module (Rust)
```rust
// src-tauri/src/modules/socket_server.rs
use tokio::net::{TcpListener, TcpStream};
use tokio::io::{AsyncReadExt, AsyncWriteExt};
use tokio_rustls::{TlsAcceptor, server::TlsStream};
use rustls::{ServerConfig, Certificate, PrivateKey};
use std::sync::Arc;

const PORT: u16 = 8888;

pub struct SocketServer {
    listener: Option<TcpListener>,
    tls_acceptor: Arc<TlsAcceptor>,
}

impl SocketServer {
    pub async fn new() -> Result<Self, Box<dyn std::error::Error>> {
        // Generate self-signed certificate
        let (cert, key) = generate_self_signed_cert()?;
        
        let config = ServerConfig::builder()
            .with_safe_defaults()
            .with_no_client_auth()
            .with_single_cert(vec![cert], key)?;
        
        let acceptor = TlsAcceptor::from(Arc::new(config));
        
        Ok(Self {
            listener: None,
            tls_acceptor: Arc::new(acceptor),
        })
    }
    
    pub async fn start(&mut self) -> Result<(), Box<dyn std::error::Error>> {
        let listener = TcpListener::bind(format!("0.0.0.0:{}", PORT)).await?;
        self.listener = Some(listener);
        
        // Accept connections in background
        let acceptor = self.tls_acceptor.clone();
        let listener = self.listener.as_ref().unwrap().try_clone()?;
        
        tokio::spawn(async move {
            loop {
                match listener.accept().await {
                    Ok((stream, addr)) => {
                        let acceptor = acceptor.clone();
                        tokio::spawn(async move {
                            if let Err(e) = handle_client(stream, acceptor).await {
                                eprintln!("Error handling client {}: {}", addr, e);
                            }
                        });
                    }
                    Err(e) => {
                        eprintln!("Accept error: {}", e);
                    }
                }
            }
        });
        
        Ok(())
    }
}

async fn handle_client(
    stream: TcpStream,
    acceptor: Arc<TlsAcceptor>
) -> Result<(), Box<dyn std::error::Error>> {
    let mut tls_stream = acceptor.accept(stream).await?;
    
    // Read transfer request
    let request = read_message(&mut tls_stream).await?;
    
    // Show accept dialog (emit event to frontend)
    // Wait for user response
    
    // Send response
    write_message(&mut tls_stream, &response).await?;
    
    // Receive files
    receive_files(&mut tls_stream).await?;
    
    Ok(())
}

async fn read_message(
    stream: &mut TlsStream<TcpStream>
) -> Result<serde_json::Value, Box<dyn std::error::Error>> {
    let mut buf = vec![0u8; 4096];
    let n = stream.read(&mut buf).await?;
    let message = serde_json::from_slice(&buf[..n])?;
    Ok(message)
}

async fn write_message(
    stream: &mut TlsStream<TcpStream>,
    message: &serde_json::Value
) -> Result<(), Box<dyn std::error::Error>> {
    let data = serde_json::to_vec(message)?;
    stream.write_all(&data).await?;
    stream.flush().await?;
    Ok(())
}

fn generate_self_signed_cert() -> Result<(Certificate, PrivateKey), Box<dyn std::error::Error>> {
    // Implementation for generating self-signed certificate
    // Using rcgen crate or similar
    unimplemented!("Certificate generation")
}
```

#### Tauri Commands (Rust → JS Bridge)
```rust
// src-tauri/src/main.rs
#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

mod modules;

use tauri::Manager;
use modules::{ble_discovery::BleDiscovery, socket_server::SocketServer};

#[tauri::command]
async fn start_discovery(
    state: tauri::State<'_, AppState>
) -> Result<(), String> {
    state.ble.start_discovery().await
        .map_err(|e| e.to_string())
}

#[tauri::command]
async fn stop_discovery(
    state: tauri::State<'_, AppState>
) -> Result<(), String> {
    state.ble.stop_discovery().await
        .map_err(|e| e.to_string())
}

#[tauri::command]
async fn send_files(
    host: String,
    port: u16,
    files: Vec<String>,
    state: tauri::State<'_, AppState>
) -> Result<String, String> {
    // Implementation for sending files
    Ok("transfer_id".to_string())
}

struct AppState {
    ble: BleDiscovery,
    server: SocketServer,
}

fn main() {
    tauri::Builder::default()
        .setup(|app| {
            let ble = BleDiscovery::new()?;
            let server = SocketServer::new()?;
            
            app.manage(AppState { ble, server });
            Ok(())
        })
        .invoke_handler(tauri::generate_handler![
            start_discovery,
            stop_discovery,
            send_files
        ])
        .run(tauri::generate_context!())
        .expect("error while running tauri application");
}
```

---

## 10. Security & Privacy

### 10.1 Encryption Requirements

**Transport Layer:**
- TLS 1.3 for all socket connections
- Self-signed certificates (no CA required for local network)
- Certificate pinning for session duration
- Forward secrecy enabled

**Data at Rest:**
- Files saved in plaintext (no local encryption)
- No transfer history stored
- No metadata retention

### 10.2 Privacy Guarantees

**What We DON'T Collect:**
- User identifiable information
- Device identifiers (beyond session)
- Transfer history
- File metadata
- Location data (beyond BLE requirement)
- Analytics or telemetry
- Crash reports

**What We DO Store (Temporarily):**
- Device name (user-set, stored locally only)
- Active transfer state (cleared on completion)
- App preferences (stored locally only)

### 10.3 Threat Model

**In Scope:**
- Passive network eavesdropping → Mitigated by TLS
- Man-in-the-middle attacks → Mitigated by certificate pinning
- Unauthorized file access → Mitigated by OS permissions

**Out of Scope:**
- Device compromise (malware, rooting)
- Physical access attacks
- Social engineering
- Zero-day exploits in dependencies

**