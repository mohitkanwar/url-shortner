# Functional Requirements Document (FRD)
## Bank-Owned URL Shortener

---

## 1. Introduction

### 1.1 Purpose
The purpose of this Functional Requirements Document is to define the functional capabilities for the Bank-Owned URL Shortener system. The system shall enable creation, management, analytics, and secure usage of short URLs under the bank’s own domain, ensuring reliability, trust, compliance, and customer security.

### 1.2 Intended Audience
- Business stakeholders
- Product teams
- Architecture teams
- Development teams
- Information Security
- Compliance
- QA

---

## 2. Functional Scope
The system will provide URL shortening functionality, link lifecycle management, analytics, and administrative controls. All URLs must use bank-owned domains and operate inside the bank-approved infrastructure.

---

# 3. Functional Requirements

---

## 3.1 User Roles

### 3.1.1 Anonymous User
- Can access public short URLs and get redirected
- Cannot create or manage URLs

### 3.1.2 Authenticated Bank Staff
- Can create, read, update, disable short URLs
- Can view analytics for URLs created by them

### 3.1.3 Administrator
- Can view all links
- Can disable any link
- Can manage domains
- Can view system-wide analytics

---

## 3.2 URL Creation

- **FR-1**: The system shall allow a user to submit a long URL and generate a shortened URL.
- **FR-2**: The short URL shall always use a bank-owned domain.
- **FR-3**: Users may optionally set a custom alias; system must reject duplicates and restricted words.
- **FR-4**: System shall auto-generate an alias if none provided.
- **FR-5**: System must validate URL format and allowed schemes (http/https).
- **FR-6**: User may add title, description, and tags.

---

## 3.3 Link Lifecycle Management

- **FR-7**: Users may modify long URL, expiry date, and tags.
- **FR-8**: System shall support:
    - No expiry
    - Expiry on date
    - Expiry after number of clicks
    - Manual disable
- **FR-9**: User may disable an active short URL.
- **FR-10**: System must support bulk disable and tagging.

---

## 3.4 URL Redirection

- **FR-11**: System shall redirect to the original URL.
- **FR-12**: System must support HTTP 302 (default) and HTTP 301.
- **FR-13**: Unknown links must show user-friendly message.
- **FR-14**: Expired links must not redirect.

---

## 3.5 Analytics

- **FR-15**: System must capture click events including:
    - Timestamp, referrer, user agent, device, country*
- **FR-16**: Provide dashboards (total clicks, time-based, referrers, devices).
- **FR-17**: Users can export analytics as CSV/Excel.
- **FR-18**: Support tagging URLs for campaigns.

---

## 3.6 Access Control

- **FR-19**: Only authenticated users can create/manage links.
- **FR-20**: Users can only view/manage their own links.
- **FR-21**: Admin may disable any link and block malicious content.

---

## 3.7 Domain Management

- **FR-22**: System shall allow configuration of multiple bank-owned domains.
- **FR-23**: Domain must be verified through DNS before use.

---

## 3.8 Security & Compliance

- **FR-24**: System shall validate URLs against malicious domains and internal blacklists.
- **FR-25**: System must log creation, changes, disables, and admin actions.
- **FR-26**: Analytics must be stored only inside bank-approved infrastructure.

---

## 3.9 System Administration

- **FR-27**: Admin console must provide complete inventory, domain management, and analytics.
- **FR-28**: Admin must be notified of suspicious usage patterns.

---

# 4. Interfaces

| Interface | Function |
|---|---|
| Web UI | Used by marketing and internal users |
| REST API | Used by bank digital systems |
| Admin console | Used by administrators |
| Logs / SIEM | Compliance and audit |

---

# 5. Data Requirements

The system must store:
- Alias
- Long URL
- Creator
- Created date
- Expiry date
- Status
- Click count
- Analytics events

---

# 6. Constraints
- Must use bank-owned domains only
- Must store all data internally
- Must comply with cybersecurity and compliance rules
- Must support enterprise authentication

---

# 7. Acceptance Criteria
- User can create short link
- Link uses bank domain
- Link opens on mobile apps
- Link analytics captured
- Admin can disable any link
- Expired links must block access
- Audit logs enabled

---

# 8. Out-of-Scope (Phase 1)
- Public access to create links
- Third-party shorteners
- Geo-routing
- AI analytics
- Deep marketing automation

---

