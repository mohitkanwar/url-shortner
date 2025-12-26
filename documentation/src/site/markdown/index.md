# 1. Overview
##   1.1 Introduction

A URL shortener is a service that converts long URLs into shorter, more manageable links that are easier to share, type, and remember.

In a banking context, we frequently need to share URLs with customers (for statements, campaigns, product pages, journey deep links, etc.). 
These URLs can often be:
* Very long due to technical parameters (tracking IDs, encryption tokens, deep-link parameters). 
* Broken or truncated by certain mobile apps or messaging channels, making them unclickable. 
* Difficult to remember or communicate verbally (e.g., on calls or printed material).

## 1.2 Problem Statement

Currently, many banks rely on public third-party URL shortening services such as TinyURL or Bitly. While these services solve the usability problem of long URLs, they introduce several critical issues for a bank:

* **Domain & Branding** : Official bank communication is expected to come from the bank’s own domain.
* **Third-party domains** :  (e.g., bit.ly/xyz) can confuse customers and reduce trust.
* **Security & Trust** : Customers are trained to be wary of unknown or suspicious domains to avoid phishing.  Short links on external domains may be flagged as unsafe by security tools or customers themselves.

* **Compliance & Data Residency** : Using third-party URL shorteners may route click and usage data through external systems and jurisdictions.
This can conflict with regulatory, legal, or internal policies on data residency, retention, and auditability.

* **Deliverability & Channel Limitations** Certain channels (SMS, WhatsApp, email clients, in-app messages) may truncate long URLs.
Truncated URLs become unclickable, leading to poor customer experience and reduced conversion.

* **Limited Control & Governance** The bank has limited ability to enforce custom policies (expiry, access control, whitelisting).

* **Monitor misuse and phishing** 
* **Analytics** : Integrate deeply with internal systems (CRM, campaigns, customer 360).

## 1.3 Need for a Self-Hosted URL Shortener

To address the above issues, the bank requires a self-hosted URL shortener that:

Operates entirely within the bank’s infrastructure or approved cloud environment.

Uses only bank-owned domains, so that every short URL looks like:

https://go.bankname.com/abc123  
https://bankname.in/l/card-offer-2025




Provides full control over:

* Link lifecycle (creation, modification, expiry, deactivation).

* Security policies (whitelisting/blacklisting, internal-only links, access restrictions).

* Audit logging and analytics, compliant with regulatory requirements.

## 1.4 Scope


### In Scope

* URL shortening service 
* Bank-owned domain support 
* Link expiration policies 
* Ability to disable / delete links 
* Internal analytics 
* Link usage dashboard 
* Internal admin panel 

* Event logging & auditing

### Out of Scope (initial phase)

* Security / access privileges (It should be managed by the original URL)
* Paid subscription models 
* External integrations with public shortener providers 
* Geo-based routing 
* Deep AI-powered analytics