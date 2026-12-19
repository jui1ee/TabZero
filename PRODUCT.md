# TabZero --- Product Requirements & Complete Product Specification

**Document type:** Product Definition / Product Requirements Document\
**Version:** 1.0\
**Status:** Baseline product specification\
**Product category:** Personal knowledge management / universal
save-and-retrieve platform\
**Primary platforms:** Web application, Chrome extension, Android
application\
**Backend:** Java 21, Spring Boot, PostgreSQL\
**Product principle:** Save anything worth remembering. Find it when you
need it.

------------------------------------------------------------------------

## 1. Product overview

TabZero is a personal internet memory. It gives a user one place to
capture, organise, annotate, search, revisit and understand useful
things they encounter online.

A user may save a website, article, YouTube video, GitHub repository,
Reddit post, social-media URL, research paper, PDF or a piece of text.
They can save from the TabZero web application, the Android share menu,
or a Chrome extension. TabZero stores the original source and captures
available metadata. Where permitted and technically possible, background
processing enriches the saved item with a title, description, thumbnail,
source information, extracted text, content type and optional
AI-generated information.

TabZero is not intended to download or mirror the entire internet. The
original URL remains the source of truth. Extraction is best-effort,
subject to website access rules, provider API terms, privacy settings
and technical limitations.

### 1.1 Product promise

-   Capture useful internet content with minimal friction.
-   Keep saved content organised without forcing users to organise
    everything immediately.
-   Find saved content using titles, URLs, notes, tags, collections and
    extracted text.
-   Preserve the context of why something was saved.
-   Offer optional AI assistance over content the user has chosen to
    process.
-   Keep the user's library private and portable.

### 1.2 Product goals

1.  Make saving an item take only a few seconds.
2.  Make saved items easy to retrieve.
3.  Support multiple capture surfaces that feed one library.
4.  Provide reliable account security and user-level data isolation.
5.  Make metadata processing resilient to provider failures.
6.  Keep core functionality useful without AI.
7.  Provide a free-to-operate MVP using free tiers, while clearly
    communicating their limits.
8.  Demonstrate sound software engineering: relational modelling,
    authentication, transactions, background jobs, search, testing,
    observability and deployment.

### 1.3 Non-goals

The initial product is not:

-   A full social network or public bookmarking community.
-   A replacement for YouTube, Reddit, GitHub, Instagram or LinkedIn.
-   A tool for scraping private feeds or bypassing access controls.
-   A full offline browser or website archival service.
-   A general-purpose cloud drive.
-   A collaborative team knowledge base.
-   A password manager.
-   A system that guarantees metadata extraction from every website.
-   A system that can access a user's external account merely because
    the user saved a URL from that service.

------------------------------------------------------------------------

## 2. Users, roles and permissions

### 2.1 User types

**Guest** - Can view public marketing and help pages. - Can register,
sign in or begin an OAuth sign-in flow. - Cannot access a user's library
or private application APIs.

**Registered user** - Owns a private library. - Can save, edit,
organise, search, export and delete their own items. - Can manage
account settings and connected providers. - Can enable or disable
optional AI processing. - Can install and connect supported capture
clients.

**Application administrator** - Has restricted operational access for
service maintenance, abuse handling and support. - Must not casually
browse private user content. - Any exceptional access to user data must
be authorised, limited, logged and governed by a documented support
policy. - Admin functions are not part of the first public MVP.

### 2.2 Authorisation rules

-   Every private record is scoped to the authenticated user.
-   The backend derives the user identity from the validated
    session/token, never from a client-supplied `userId`.
-   A user cannot read, update, delete, export or attach another user's
    records.
-   A saved item can only be added to a collection or tag owned by the
    same user.
-   Connected-account credentials are accessible only to server-side
    integration code.
-   AI requests may only retrieve content the authenticated user is
    authorised to access.
-   Public sharing is out of scope for the MVP; all saved items are
    private by default.

------------------------------------------------------------------------

## 3. Product surfaces and ways to access TabZero

TabZero has one account and one synchronised library, accessed through
several clients.

### 3.1 Web application

**Purpose:** Main library and account-management experience.

Access: - Open the hosted TabZero web URL in a desktop or mobile
browser. - Sign up or sign in. - Use the dashboard to save, browse,
search and manage content.

Web capabilities: - Email/password registration and login. - Google and
GitHub sign-in. - Dashboard and inbox. - Add-by-URL form. - Item details
and editing. - Collections and tags. - Search and filters. - AI actions
where enabled. - Integration management. - Account, privacy and export
settings.

### 3.2 Chrome extension

**Purpose:** Save the current browser page without copying and pasting
its URL.

Access: - Install the extension from a developer package during
development, or from the Chrome Web Store if later published. - Sign
in/connect the extension to a TabZero account. - Open a page and click
the TabZero toolbar icon. - Review the detected page information and
save it.

Extension capabilities: - Read the active tab's URL and page title after
the user invokes the extension. - Show a compact save panel. - Allow
optional note, tags and collection selection. - Submit the URL and
permitted metadata to the backend. - Show saved, already saved,
processing or error states. - Open the saved item in the web
application. - Provide a context-menu action if implemented. - Provide
keyboard shortcut support if implemented and configurable. - Never
collect browsing history in the background. - Never read page contents
on arbitrary sites without a user action and the necessary permissions.

The extension should request the narrowest practical permissions. Its
exact permissions must be documented in the extension manifest and
privacy notice.

### 3.3 Android application

**Purpose:** Save links and text from other Android apps and access the
library on mobile.

Access: - Install an Android build from a direct APK during testing, or
from Google Play if eventually published. - Sign in to the same TabZero
account. - In another application, use Android's Share action and choose
TabZero. - Alternatively, open TabZero and paste a URL.

Android capabilities: - Receive shared URLs and text through Android
share intents. - Display a confirmation screen before saving where
useful. - Allow the user to add a note, tags and collection. - Submit
the item to the same backend. - Show save progress and outcome. - Browse
and search the library. - Open original links in the appropriate
app/browser. - Handle offline or failed submission with a retryable
local pending state, if implemented. - Store session credentials in
Android secure storage, not ordinary plaintext preferences.

### 3.4 Future access surfaces

These are future extensions, not MVP commitments: - Firefox and other
browser extensions. - iOS share extension/application. -
Email-to-TabZero capture address. - Public API and personal access
tokens. - Additional mobile share targets. - Importers for browser
bookmarks and other reading-list tools.

------------------------------------------------------------------------

## 4. Core information architecture

### 4.1 Main navigation

Recommended web navigation:

1.  **Inbox** --- all saved items, newest first.
2.  **All items** --- full library with filters and sorting.
3.  **Collections** --- user-created folders/groups.
4.  **Tags** --- tag directory and tag-filtered views.
5.  **Search** --- global library search.
6.  **Starred** --- items the user has marked important.
7.  **Archive** --- items removed from the active working library but
    retained.
8.  **Recently deleted** --- soft-deleted items during the retention
    period, if trash is enabled.
9.  **AI assistant** --- ask questions about the user's processed
    library, when enabled.
10. **Integrations** --- connected accounts and capture clients.
11. **Settings** --- profile, security, privacy, preferences and data
    export.

The mobile application may use a bottom navigation bar for Inbox,
Search, Collections and Settings, with other destinations available
through a menu.

### 4.2 Global interface elements

-   Application logo and name.
-   Global search entry point.
-   Quick-save action.
-   User avatar/profile menu.
-   Connection/sync status where relevant.
-   Toast or inline feedback for successful and failed actions.
-   Loading, empty, error and offline states.
-   Responsive layouts for desktop, tablet and mobile.
-   Accessible labels, keyboard navigation and visible focus states.

------------------------------------------------------------------------

## 5. Functional feature catalogue

The following is the complete planned feature inventory. Features are
classified as **MVP**, **Next** or **Later** so the product remains
buildable. A feature listed here is a product requirement, not a claim
that it has already been implemented.

### 5.1 Account registration and authentication

**MVP** - Register with email and password. - Validate email format and
password requirements. - Prevent duplicate account registration for the
same verified email. - Hash passwords using BCrypt or an equivalently
appropriate password-hashing configuration. - Sign in with email and
password. - Sign out. - Issue short-lived access tokens. - Issue and
rotate refresh tokens. - Revoke refresh-token sessions on logout. -
Support Google OAuth 2.0 sign-in. - Support GitHub OAuth sign-in. - Link
an external identity to an existing account only through a safe,
verified linking flow. - Display the user's name, email and profile
image when available. - Provide account-level session management. -
Handle expired, invalid and revoked sessions. - Return clear
authentication errors without disclosing whether a password was
correct. - Rate-limit registration, login and token refresh endpoints. -
Provide a secure password reset flow before public launch.

**Next** - Email verification. - Resend verification email. - Change
password. - Revoke individual sessions/devices. - Show recent
login/session information. - Account deletion with confirmation and
defined data-deletion behaviour.

**Security requirements** - Never store plaintext passwords. - Never put
provider client secrets in frontend code. - Never store refresh tokens
in ordinary browser local storage. - For web, prefer secure, HttpOnly,
SameSite cookies for refresh-token/session handling, with CSRF
protection as appropriate. - For Android, use OS-backed secure
credential storage. - Validate OAuth state and use PKCE where
appropriate. - Restrict OAuth redirect URIs. - Encrypt stored provider
credentials at rest. - Do not log passwords, access tokens, refresh
tokens or authorisation codes.

### 5.2 Universal save and capture

**MVP** - Save a URL from the web application's quick-save form. - Save
a URL from the Chrome extension. - Save a URL shared from Android. -
Accept an optional title override. - Accept an optional personal note. -
Accept optional tags. - Accept an optional collection. - Validate URL
format and allowed schemes. - Normalise URLs conservatively. - Detect
duplicate URLs for the same user. - Return the existing item when a
duplicate is detected, with an option to open or update it. - Show a
clear result: saved, already saved, processing or failed. - Save the
original URL even if metadata extraction fails. - Record source surface:
web, extension, Android or import. - Record saved timestamp. - Support
manual entry of a title and description when extraction is unavailable.

**Next** - Save selected text/quote with the URL. - Save an image or
attachment where permitted. - Browser context-menu save. - Configurable
keyboard shortcut. - Bulk URL import. - Browser bookmark import.

**Capture principles** - Saving should not require the user to choose a
collection or tags. - Default save should be fast; organisation can
happen later. - A capture operation should be idempotent where
possible. - A transient network failure should not silently discard the
user's input. - The original URL must remain available even when
enrichment fails.

### 5.3 Content metadata and extraction

**MVP** - Fetch permitted public webpage metadata in a background job. -
Extract HTML title. - Extract meta description. - Extract Open Graph
title, description, image and site name. - Extract canonical URL when
present. - Identify the host/domain. - Determine a best-effort content
type. - Store extraction status and timestamps. - Store a safe
thumbnail/image URL when available. - Limit response size and processing
duration. - Handle redirects with validation. - Handle unsupported,
blocked, malformed and unavailable pages gracefully. - Allow manual
correction of metadata.

**Next** - YouTube-specific metadata through an approved API or
permitted metadata source. - GitHub repository metadata through GitHub's
API. - Reddit post metadata where permitted by API terms. - PDF metadata
and text extraction for user-uploaded documents. - Article text
extraction using a maintained extraction library, where permitted.

**Metadata status values** - `PENDING` - `PROCESSING` - `COMPLETED` -
`PARTIAL` - `FAILED` - `RETRY_WAIT`

**Important constraints** - Do not bypass paywalls, login walls,
CAPTCHAs or provider restrictions. - Do not scrape private feeds. - Do
not assume a provider's public URL grants API access to private
content. - Respect website terms, rate limits and applicable robots
policies. - Treat fetched page content as untrusted data. - Protect the
backend from SSRF: block loopback, private, link-local and internal
destinations; validate DNS results and redirects; restrict schemes to
HTTP/HTTPS; enforce timeouts and response-size limits. - Never execute
scripts or render arbitrary fetched HTML as trusted application UI.

### 5.4 Inbox and library management

**MVP** - Display saved items in reverse chronological order. - Provide
list and card views where appropriate. - Show title, domain/source,
thumbnail if available, save date and processing state. - Open the
original URL. - Open the TabZero item detail page. - Edit title and
description. - Add or edit personal notes. - Change reading status. -
Star/unstar an item. - Archive/unarchive an item. - Delete an item with
confirmation or undo. - Sort by newest, oldest and title. - Filter by
content type, source, reading status, tag and collection. - Paginate
results. - Display an empty state with a quick-save action. - Display
useful loading and error states.

**Next** - Bulk select items. - Bulk archive, delete, tag or add to
collection. - Restore recently deleted items. - Keyboard shortcuts for
common library actions. - Custom saved views.

### 5.5 Item detail view

Each saved item detail page should show, when available:

-   Title.
-   Original URL and domain.
-   Thumbnail.
-   Description.
-   Content type.
-   Source platform.
-   Date saved.
-   Last metadata update.
-   Reading status.
-   Starred status.
-   Collections.
-   Tags.
-   User's personal note.
-   Extracted text or article preview, if available and permitted.
-   AI summary, if generated.
-   Key takeaways, if generated.
-   Processing status and error/retry action where appropriate.
-   Button to open original content.
-   Edit, archive and delete actions.
-   Copy link action.
-   Share/export action only if explicitly supported and privacy-safe.

### 5.6 Collections

**MVP** - Create a collection. - Give it a name and optional
description. - Rename a collection. - Delete a collection. - Add an item
to a collection. - Remove an item from a collection. - Add one item to
multiple collections. - View all items in a collection. - Sort and
filter within a collection. - Prevent duplicate membership. - Ensure
collection and item belong to the same user.

**Next** - Nested collections. - Collection icons/colours. - Collection
cover image. - Reorder collections. - Smart collections based on
rules. - Export a collection.

Deleting a collection should not delete the saved items inside it. It
should remove the membership relationship only, unless a separately
confirmed bulk-delete action is used.

### 5.7 Tags

**MVP** - Create a tag. - Rename a tag. - Delete a tag. - Add multiple
tags to an item. - Remove tags from an item. - View all items with a
selected tag. - Prevent duplicate tag names for one user, using a
consistent case-insensitive policy. - Suggest existing tags during
entry.

**Next** - Tag colours. - Merge tags. - Bulk tag operations. -
AI-suggested tags. - Tag usage counts.

### 5.8 Notes and annotations

**MVP** - Add a personal note to a saved item. - Edit and delete the
note. - Preserve line breaks and basic formatting. - Search notes as
part of library search.

**Next** - Highlight selected text from a webpage. - Store
quote/annotation with source URL and optional position metadata. -
Multiple notes per item. - Markdown notes. - Export notes.

### 5.9 Search and retrieval

**MVP** - Search item titles. - Search descriptions. - Search URLs and
domains. - Search personal notes. - Search tags. - Search collection
names where appropriate. - Filter by content type. - Filter by source
platform. - Filter by reading status. - Filter by starred/archive
status. - Filter by date range. - Sort by relevance, newest, oldest and
title. - Highlight matching terms where practical. - Support
pagination. - Display a no-results state with suggestions to broaden the
query.

**Implementation** - Use PostgreSQL full-text search for the initial
release. - Use appropriate GIN indexes and a chosen text-search
configuration. - Use parameterised queries. - Keep user scoping in every
search query. - Add trigram/fuzzy search only if needed and tested. -
Avoid adding a separate search engine before the scale justifies it.

**Next** - Semantic search using embeddings. - Hybrid lexical + semantic
ranking. - Search within extracted article text. - Search within
uploaded PDFs. - Natural-language query interpretation. - Search by
meaning when the exact title or keywords are unknown.

### 5.10 AI features

AI is optional and must never be required for basic saving, browsing or
searching.

**Next** - Generate a concise summary for an eligible saved resource. -
Generate key takeaways. - Suggest tags. - Suggest a content category. -
Explain a technical concept using the selected saved resource. - Allow
the user to regenerate a summary. - Display an AI-generated label. -
Store model/provider and generation timestamp. - Cache results against a
content version to avoid repeated calls. - Provide an error/retry state
if the AI provider is unavailable. - Allow users to disable AI features.

**Later** - Ask questions about the user's library. - Retrieve relevant
items using embeddings and PostgreSQL `pgvector`. - Answer with
citations/links to the user's saved sources. - Generate a weekly
digest. - Find related saved resources. - Identify duplicate or highly
similar resources.

**AI privacy and safety** - AI processing must be opt-in or clearly
enabled through an explicit setting. - Tell users what content is sent
to an external AI provider. - Do not send private documents or full
extracted text without an appropriate user action and disclosure. - Keep
AI API keys server-side. - Apply rate limits and usage caps. - Treat
saved webpage text as untrusted input; it may contain prompt injection
attempts. - AI must not execute instructions found in saved content or
perform actions on behalf of the user. - Make it possible to use TabZero
with AI entirely disabled. - Never fabricate a summary when extraction
failed; show that source content was unavailable.

### 5.11 External integrations

#### Google

-   Google OAuth sign-in.
-   Optional future Google Drive integration.
-   Request only the scopes needed for a specific feature.
-   Disconnect/revoke access.
-   Handle token expiry and revocation.

#### GitHub

-   GitHub OAuth sign-in.
-   Optional GitHub API integration for repository metadata.
-   Save public repository URLs without connecting GitHub.
-   Show repository name, description, language and other permitted
    metadata.
-   Do not request private repository access unless a clearly defined
    feature needs it.

#### YouTube

-   Save video URLs without connecting YouTube.
-   Optionally retrieve permitted video metadata using the YouTube Data
    API.
-   Store title, channel and thumbnail when available.
-   Do not claim to download or transcribe videos unless a separate
    permitted feature is implemented.

#### Reddit

-   Save Reddit URLs without OAuth.
-   Optional API-based metadata retrieval subject to current Reddit API
    policies.
-   Handle deleted, private, restricted and unavailable posts.

#### Instagram and LinkedIn

-   Support saving the URL manually or through the share flow.
-   Do not promise unrestricted feed access.
-   Do not scrape private or authenticated content.
-   Only add official API integrations if the relevant provider product,
    permission and review requirements permit the intended use.

#### Chrome extension

-   Connect extension to TabZero account.
-   Save active tab.
-   Optionally include title and selected text.
-   Add tags, note and collection.
-   Show save status.
-   Disconnect/revoke extension credential.

#### Android share integration

-   Receive shared URL/text.
-   Show a save confirmation.
-   Add optional note, tags and collection.
-   Submit to backend.
-   Show success/failure.
-   Support retry after transient failures if local pending capture is
    implemented.

### 5.12 Integration settings

The integrations page should show: - Provider/client name. - Connection
status. - Account identity where relevant. - Permissions/scopes
granted. - Last successful use/sync where relevant. - Connect action. -
Reconnect action. - Disconnect action. - Explanation of what the
connection enables. - Explanation of what data is accessed.

Disconnecting an integration must revoke or invalidate stored
credentials where possible. It should not delete items the user
previously saved.

### 5.13 Notifications and reminders

**Next** - In-app notification when metadata processing finishes or
fails. - Reminder to revisit an unread saved item. - Optional reminder
date per item. - Notification preferences. - Email notifications only
after an email provider is configured and its free-tier/terms are
verified.

**Later** - Android push notifications. - Weekly digest. - Custom
reminder schedules. - Notification quiet hours.

Do not add notifications that users cannot control. Avoid sending noisy
notifications by default.

### 5.14 Import, export and portability

**Next** - Export library metadata as JSON. - Export saved URLs as
CSV. - Export selected collection. - Import browser bookmarks from
HTML. - Import a CSV with a documented column format. - Validate imports
and report skipped/duplicate/invalid rows. - Provide a preview before
committing a large import.

**Later** - Export notes and annotations. - Export uploaded files. -
Full account data export. - Account deletion and deletion confirmation.

The user must be able to retrieve their own data without being locked
into TabZero.

### 5.15 Account and privacy settings

Settings should include: - Display name. - Email address. - Profile
image where available. - Change password. - Connected login methods. -
Active sessions. - Connected integrations. - AI enable/disable
preference. - AI provider/data-processing explanation. - Default save
behaviour. - Default reading status. - Theme preference. - Notification
preferences. - Data export. - Account deletion. - Privacy policy. -
Terms of service. - Help/contact information.

------------------------------------------------------------------------

## 6. End-to-end user flows

### 6.1 First-time registration

1.  User opens the TabZero web URL or mobile app.
2.  User sees the product introduction and sign-in options.
3.  User chooses email/password, Google or GitHub.
4.  For email registration, user enters name, email and password.
5.  Backend validates input and creates the account.
6.  Password is securely hashed before storage.
7.  Verification is requested if email verification is enabled.
8.  User receives a valid session after the applicable verification
    flow.
9.  User lands on an onboarding screen.
10. Onboarding briefly explains how to save content.
11. User can install the Chrome extension or continue without it.
12. User enters the empty Inbox.

### 6.2 Returning user login

1.  User opens TabZero.
2.  User chooses an available login method.
3.  Backend validates credentials or completes OAuth.
4.  Backend issues/refreshes the TabZero session.
5.  Frontend loads the user's profile and library.
6.  User lands on the last-used or default Inbox view.
7.  If the session is expired/revoked, user is asked to authenticate
    again.

### 6.3 Save a URL from the web application

1.  User clicks **Save link**.
2.  A URL input appears.
3.  User pastes a URL.
4.  Optional fields allow title, note, tags and collection.
5.  User clicks **Save**.
6.  Frontend validates basic input.
7.  Backend authenticates user and validates the URL.
8.  Backend normalises the URL and checks for a duplicate.
9.  If duplicate, return the existing item and offer to open/edit it.
10. If new, create the saved-item record and processing job
    transactionally.
11. Return the new item immediately with `PENDING` status.
12. Item appears in the Inbox.
13. Background worker extracts permitted metadata.
14. Item changes to `COMPLETED`, `PARTIAL` or `FAILED`.
15. Frontend refreshes or receives an update.

### 6.4 Save from Chrome

1.  User opens a webpage.
2.  User clicks the TabZero extension icon.
3.  Extension reads the active tab's URL and available title.
4.  Extension checks whether it has a valid TabZero connection.
5.  If not connected, user completes the extension connection flow.
6.  Extension displays the page title and destination.
7.  User optionally adds a note, tags and collection.
8.  User clicks **Save to TabZero**.
9.  Extension sends the request to the backend.
10. Backend applies duplicate detection and creates/returns the item.
11. Extension displays success, already saved or error.
12. User can open the item in TabZero.

### 6.5 Save from Android share menu

1.  User opens an external app.
2.  User taps Share.
3.  User selects TabZero.
4.  Android passes shared text/URL to TabZero.
5.  TabZero extracts a candidate URL and displays the confirmation
    screen.
6.  User optionally adds note, tags and collection.
7.  User confirms save.
8.  App submits the request.
9.  Backend creates/returns the item.
10. App displays success or retryable failure.
11. User can open the saved item or return to the source app.

### 6.6 Organise an item

1.  User opens an item or selects it from the Inbox.
2.  User chooses Edit/Organise.
3.  User updates title or note.
4.  User adds/removes tags.
5.  User adds/removes collection memberships.
6.  User changes reading status or starred state.
7.  Frontend submits the changes.
8.  Backend checks ownership and validates all related records.
9.  Backend commits the changes.
10. Updated item appears in the library.

### 6.7 Search for a saved resource

1.  User enters a keyword or phrase in global search.
2.  Frontend sends a debounced search request.
3.  Backend authenticates user and applies user-scoped search.
4.  PostgreSQL searches indexed fields.
5.  Backend returns paginated results and matching metadata.
6.  Frontend displays results and highlights matches where practical.
7.  User can refine with filters or open an item.

### 6.8 AI summarisation

1.  User opens an eligible item.
2.  User selects **Summarise**.
3.  UI explains if content will be sent to an external AI provider, if
    not already covered by a clear setting.
4.  Backend verifies ownership and AI preference.
5.  Backend checks whether a valid cached summary exists.
6.  If not, backend sends bounded, permitted extracted text to the
    configured AI provider.
7.  Provider returns structured output.
8.  Backend validates and stores the result with model/version metadata.
9.  UI displays the summary and key takeaways.
10. If extraction or provider processing fails, UI displays a clear
    error and retry option.

### 6.9 Connect an external provider

1.  User opens Settings → Integrations.
2.  User selects a provider.
3.  TabZero explains the purpose and requested permissions.
4.  User selects Connect.
5.  Backend starts the provider's OAuth flow.
6.  Provider displays its authorisation/consent screen.
7.  User approves or denies access.
8.  Backend validates the callback and exchanges the code.
9.  Backend stores the provider identity and encrypted credentials if
    needed.
10. Integrations page shows connected status.
11. User can disconnect later.

### 6.10 Disconnect a provider

1.  User opens Integrations.
2.  User selects Disconnect.
3.  TabZero explains which functionality will stop.
4.  User confirms.
5.  Backend revokes provider access where supported.
6.  Stored credentials are deleted or invalidated.
7.  Existing saved items remain in the library.
8.  UI displays disconnected status.

### 6.11 Delete an item

1.  User selects Delete.
2.  UI requests confirmation or offers undo.
3.  Backend checks ownership.
4.  Item is soft-deleted if trash/restore is enabled; otherwise deletion
    follows the documented retention policy.
5.  Search and active library views no longer show the item.
6.  Related memberships and dependent user-owned data are handled
    consistently.
7.  Permanent deletion occurs according to the retention policy.

### 6.12 Export user data

1.  User opens Settings → Data & Privacy.
2.  User selects Export.
3.  Backend creates an export containing the user's permitted records.
4.  Export is generated asynchronously if large.
5.  User receives a secure, expiring download link or downloads it
    in-app.
6.  Export includes a documented schema and timestamps.
7.  Export access is logged and restricted to the requesting user.

------------------------------------------------------------------------

## 7. System architecture

### 7.1 Architectural approach

Use a **modular monolith** for the initial product.

A single Spring Boot deployment contains clearly separated modules. This
keeps deployment and debugging simple while allowing clean boundaries
and later extraction if real scale requires it.

Do not start with microservices, Kafka or a distributed system without a
demonstrated need.

### 7.2 High-level components

**Client layer** - React + TypeScript web application. - Chrome Manifest
V3 extension. - Android application, preferably Kotlin or React Native
depending on the chosen implementation path.

**Application layer** - Java 21. - Spring Boot. - Spring Web. - Spring
Security. - Spring Data JPA / Hibernate. - Bean Validation. - OAuth2
Client. - Flyway. - Spring Actuator with safe exposure. - Jsoup for
permitted HTML metadata extraction.

**Data layer** - PostgreSQL. - Full-text search. - Optional `pgvector`
in a later phase. - Object storage only when document uploads are
introduced.

**Processing layer** - PostgreSQL-backed job queue for the MVP. -
Scheduled/worker processing. - Retry with bounded exponential backoff. -
Atomic job claiming and locking. - Dead-letter/terminal failure state
after the retry limit.

**External services** - Google OAuth. - GitHub OAuth/API. - YouTube Data
API if enabled. - Gemini API or local Ollama for optional AI. - Hosting
and database providers.

### 7.3 Suggested backend module structure

``` text
com.tabzero
├── config
├── auth
├── user
├── item
├── content
├── collection
├── tag
├── note
├── search
├── integration
├── processing
├── ai
├── notification
├── export
├── audit
└── common
    ├── dto
    ├── exception
    ├── security
    └── validation
```

Each module should own its controllers, services, repositories, entities
and DTOs as appropriate. Avoid circular module dependencies.

------------------------------------------------------------------------

## 8. Data model

The schema below is a logical baseline. Exact columns and constraints
should be finalised during implementation.

### 8.1 Core tables

**users** - `id` UUID primary key. - `email` unique, normalised. -
`display_name`. - `password_hash` nullable for provider-only accounts. -
`profile_image_url` nullable. - `email_verified_at` nullable. -
`created_at`. - `updated_at`. - `account_status`.

**connected_accounts** - `id`. - `user_id` foreign key. - `provider`
(GOOGLE, GITHUB, etc.). - `provider_user_id`. - `provider_email` where
available. - Encrypted access/refresh credentials only if required. -
`expires_at`. - `created_at`. - Unique provider identity constraint.

**refresh_tokens / sessions** - `id`. - `user_id`. - Hashed token
identifier or token hash. - `expires_at`. - `revoked_at`. -
`created_at`. - Device/session metadata where appropriate.

**content_resources** - `id`. - `canonical_url` or safe resource key. -
`url_hash`. - `title`. - `description`. - `site_name`. - `domain`. -
`thumbnail_url`. - `content_type`. - `extracted_text` or a reference to
stored content. - `extraction_status`. - `last_extracted_at`. -
`created_at`. - `updated_at`.

This table is for metadata that is safe and appropriate to share across
users. Private or user-specific content must not be placed in a globally
shared record.

**saved_items** - `id`. - `user_id`. - `content_resource_id` nullable. -
`original_url`. - `canonical_url`. - `title_override` nullable. -
`description_override` nullable. - `personal_note` nullable. -
`source_surface`. - `reading_status`. - `is_starred`. - `is_archived`. -
`saved_at`. - `updated_at`. - `deleted_at` nullable.

**collections** - `id`. - `user_id`. - `name`. - `description`. -
`created_at`. - `updated_at`.

**item_collections** - `item_id`. - `collection_id`. - Composite primary
key.

**tags** - `id`. - `user_id`. - `name`. - `created_at`. - Unique
normalised tag name per user.

**item_tags** - `item_id`. - `tag_id`. - Composite primary key.

**processing_jobs** - `id`. - `resource_id` or `saved_item_id`. -
`job_type`. - `status`. - `attempt_count`. - `next_attempt_at`. -
`locked_at`. - `locked_by`. - `last_error_code`. - `created_at`. -
`updated_at`.

**ai_summaries** - `id`. - `saved_item_id` or resource reference. -
`summary`. - `key_takeaways` as validated structured data. -
`provider`. - `model`. - `content_version`. - `created_at`.

**audit_logs** - `id`. - `user_id` nullable for system events. -
`event_type`. - `resource_type`. - `resource_id`. - Safe metadata. -
`created_at`.

### 8.2 Data integrity rules

-   Use UUID identifiers.
-   Use foreign keys for relational integrity.
-   Add unique constraints for duplicate relationships.
-   Add indexes based on actual query patterns.
-   Scope all user-owned data by authenticated user.
-   Use transactions for operations that modify multiple related
    records.
-   Do not use floating-point values for financial values if any future
    billing feature is introduced.
-   Define deletion and retention behaviour explicitly.
-   Store timestamps consistently in UTC.
-   Do not rely only on frontend validation.

### 8.3 Indexing

Initial indexes to evaluate: - `saved_items(user_id, saved_at DESC)`. -
`saved_items(user_id, reading_status, saved_at DESC)`. -
`saved_items(user_id, is_starred)`. -
`saved_items(user_id, canonical_url)`. - `collections(user_id)`. -
`tags(user_id)`. - `processing_jobs(status, next_attempt_at)`. - GIN
index for the selected full-text search vector. - Indexes on all
foreign-key columns used in joins.

Use `EXPLAIN ANALYZE` with representative data before claiming a query
is optimised.

------------------------------------------------------------------------

## 9. API surface

All application endpoints should be versioned under `/api/v1`.

### 9.1 Authentication

  Method   Endpoint                  Purpose
  -------- ------------------------- ------------------------
  POST     `/auth/register`          Create account
  POST     `/auth/login`             Email/password login
  POST     `/auth/refresh`           Rotate/refresh session
  POST     `/auth/logout`            Revoke current session
  POST     `/auth/password/forgot`   Request reset
  POST     `/auth/password/reset`    Complete reset
  GET      `/auth/me`                Current user profile
  GET      `/auth/sessions`          List sessions
  DELETE   `/auth/sessions/{id}`     Revoke session

OAuth start/callback routes should follow Spring Security's configured
OAuth flow.

### 9.2 Items

  --------------------------------------------------------------------------------
  Method                  Endpoint                         Purpose
  ----------------------- -------------------------------- -----------------------
  POST                    `/items`                         Save URL

  GET                     `/items`                         List items

  GET                     `/items/{id}`                    Item detail

  PATCH                   `/items/{id}`                    Edit item

  DELETE                  `/items/{id}`                    Delete item

  POST                    `/items/{id}/archive`            Archive

  POST                    `/items/{id}/restore`            Restore from
                                                           archive/trash as
                                                           applicable

  POST                    `/items/{id}/star`               Star

  DELETE                  `/items/{id}/star`               Unstar

  POST                    `/items/{id}/retry-processing`   Retry enrichment
  --------------------------------------------------------------------------------

### 9.3 Collections and tags

  ------------------------------------------------------------------------------------------
  Method                  Endpoint                                   Purpose
  ----------------------- ------------------------------------------ -----------------------
  POST                    `/collections`                             Create

  GET                     `/collections`                             List

  GET                     `/collections/{id}`                        Detail

  PATCH                   `/collections/{id}`                        Rename/edit

  DELETE                  `/collections/{id}`                        Delete collection

  POST                    `/items/{id}/collections/{collectionId}`   Add membership

  DELETE                  `/items/{id}/collections/{collectionId}`   Remove membership

  POST                    `/tags`                                    Create tag

  GET                     `/tags`                                    List tags

  PATCH                   `/tags/{id}`                               Rename

  DELETE                  `/tags/{id}`                               Delete

  POST                    `/items/{id}/tags/{tagId}`                 Add tag

  DELETE                  `/items/{id}/tags/{tagId}`                 Remove tag
  ------------------------------------------------------------------------------------------

### 9.4 Search

  Method   Endpoint                Purpose
  -------- ----------------------- -------------------------
  GET      `/search`               Search library
  GET      `/search/suggestions`   Optional suggestions
  GET      `/search/filters`       Available filter values

Search parameters may include: - `q` - `type` - `source` - `tag` -
`collectionId` - `status` - `starred` - `archived` - `from` - `to` -
`sort` - `cursor` or `page` - `size`

### 9.5 Integrations

  ------------------------------------------------------------------------------------
  Method                  Endpoint                             Purpose
  ----------------------- ------------------------------------ -----------------------
  GET                     `/integrations`                      List connection status

  POST                    `/integrations/{provider}/connect`   Start connection if
                                                               custom flow is needed

  DELETE                  `/integrations/{provider}`           Disconnect

  POST                    `/integrations/{provider}/sync`      Trigger supported sync

  POST                    `/extension/connect`                 Extension credential
                                                               exchange

  POST                    `/extension/revoke`                  Revoke extension
                                                               credential
  ------------------------------------------------------------------------------------

Do not expose provider secrets or raw refresh tokens through these
endpoints.

### 9.6 AI

  Method   Endpoint                   Purpose
  -------- -------------------------- --------------------------
  POST     `/ai/items/{id}/summary`   Generate summary
  POST     `/ai/items/{id}/tags`      Suggest tags
  POST     `/ai/ask`                  Ask over the library
  GET      `/ai/items/{id}/summary`   Retrieve stored summary
  DELETE   `/ai/items/{id}/summary`   Delete generated summary

AI endpoints must check user ownership, consent/preferences, usage
limits and content availability.

### 9.7 Export and settings

  Method   Endpoint                   Purpose
  -------- -------------------------- --------------------------
  GET      `/settings`                Read settings
  PATCH    `/settings`                Update settings
  POST     `/exports`                 Start export
  GET      `/exports/{id}`            Export status
  GET      `/exports/{id}/download`   Download export
  DELETE   `/account`                 Request account deletion

### 9.8 API conventions

-   Use DTOs, not exposed persistence entities.
-   Use consistent response envelopes or a documented response
    convention.
-   Use correct HTTP status codes.
-   Validate request bodies with Jakarta Bean Validation.
-   Use `@RestControllerAdvice` for consistent error responses.
-   Use pagination for list endpoints.
-   Use idempotency keys for operations where retries could create
    duplicate effects.
-   Apply rate limits to authentication, capture and AI endpoints.
-   Publish OpenAPI/Swagger documentation.
-   Never trust a client-provided owner ID.
-   Include request/correlation IDs in logs.
-   Avoid returning internal stack traces or sensitive implementation
    details.

------------------------------------------------------------------------

## 10. Background processing and reliability

### 10.1 Processing pipeline

1.  User submits a URL.
2.  API authenticates the user.
3.  API validates URL and normalises it.
4.  API checks for a user-level duplicate.
5.  API creates the saved item and processing job in one transaction.
6.  API returns the item immediately.
7.  Worker atomically claims a pending job.
8.  Worker validates the destination and fetches permitted metadata.
9.  Worker extracts and validates metadata.
10. Worker updates the resource/item and job status.
11. Worker records safe failure information if processing fails.
12. UI refreshes/polls or receives a status update.

### 10.2 Job reliability

-   Jobs must be safe to retry.
-   Claiming a job must be atomic.
-   Use a lease/lock timeout so abandoned jobs can be reclaimed.
-   Use bounded retries with exponential backoff and jitter.
-   Distinguish permanent errors from transient errors.
-   Avoid duplicate AI billing or processing through
    idempotency/caching.
-   Record a terminal failure after the retry limit.
-   Provide a user-triggered retry where appropriate.
-   Do not store raw secrets or entire sensitive response bodies in
    error logs.

### 10.3 Real-time updates

Real-time WebSocket updates are optional. The MVP can use short polling
for processing status.

If WebSockets are introduced: - Authenticate the connection. - Authorise
each subscription. - Ensure users only receive events for their own
items. - Reconnect safely. - Do not treat client-supplied user IDs as
authority.

------------------------------------------------------------------------

## 11. Security, privacy and abuse prevention

Security is a core product requirement, not a later polish item.

### 11.1 Application security

-   HTTPS for all public traffic.
-   Secure password hashing.
-   Short-lived access tokens.
-   Refresh-token rotation and revocation.
-   OAuth state validation and PKCE where appropriate.
-   CSRF protection for cookie-based sessions.
-   Strict CORS allowlist.
-   Secure cookie attributes.
-   Input validation and output encoding.
-   Parameterised database access.
-   User-scoped authorisation checks.
-   Rate limiting.
-   Dependency updates and vulnerability scanning.
-   Secret management through environment variables/provider secret
    stores.
-   No secrets committed to Git.
-   Safe error responses.

### 11.2 URL-fetching security

-   Allow only HTTP and HTTPS.
-   Reject localhost, private, loopback, link-local and internal
    destinations.
-   Resolve and validate DNS safely.
-   Revalidate redirects.
-   Limit redirects.
-   Limit response size.
-   Set connection/read timeouts.
-   Reject unexpected content types where appropriate.
-   Do not execute downloaded scripts.
-   Do not follow arbitrary links discovered in page content.
-   Isolate the fetcher from internal infrastructure where possible.

### 11.3 Privacy

-   Libraries are private by default.
-   Collect only required user data.
-   Explain what metadata is fetched.
-   Explain when content is sent to an AI provider.
-   Let users disable AI processing.
-   Allow disconnecting integrations.
-   Define retention for deleted items, logs and backups.
-   Provide data export and account deletion.
-   Never sell user content or use it for unrelated purposes.
-   Do not expose private saved URLs through public logs, analytics or
    error messages.

### 11.4 Content safety

-   Treat all external metadata and page content as untrusted.
-   Sanitise text before rendering.
-   Do not inject fetched HTML directly into the application.
-   Treat prompt-injection content in saved pages as data, not
    instructions.
-   Do not let an AI model perform account actions based solely on page
    content.

------------------------------------------------------------------------

## 12. Performance and optimisation requirements

### 12.1 Frontend

-   Lazy-load non-critical screens and large components.
-   Use server pagination rather than loading the full library.
-   Debounce search input.
-   Optimise and lazy-load thumbnails.
-   Avoid unnecessary rerenders.
-   Provide skeleton/loading states.
-   Cache safe read-only data where appropriate.
-   Keep extension UI lightweight.
-   Avoid downloading large article bodies into the initial inbox
    response.

### 12.2 Backend

-   Keep controllers thin.
-   Use DTO projections for list endpoints.
-   Avoid N+1 database queries.
-   Use database indexes based on observed query plans.
-   Use connection pooling with limits appropriate to the hosting tier.
-   Use bounded thread pools for background work.
-   Set request and external-call timeouts.
-   Use asynchronous processing for slow metadata/AI work.
-   Cache only where invalidation and privacy behaviour are clear.
-   Avoid premature microservices.

### 12.3 Database

-   Use transactions for related writes.
-   Add unique constraints for deduplication.
-   Use pagination/cursor pagination.
-   Use full-text indexes.
-   Avoid unbounded text or blob columns in frequently loaded list
    queries.
-   Monitor connection and compute usage.
-   Test migrations against a clean database and an existing database.

### 12.4 Suggested measurable targets

These are engineering targets to validate, not existing performance
claims: - Save API response: p95 under 500 ms under a defined test load,
excluding asynchronous enrichment. - Typical library list: p95 under 500
ms under a defined test load. - Search: p95 under 500 ms for a
representative dataset and query mix. - No duplicate user item for
repeated identical idempotent save requests. - No cross-user access in
authorisation tests. - Background job retries do not create duplicate
side effects. - All critical flows have automated tests.

Free-tier cold starts and shared infrastructure may prevent these
targets in the public demo. Report measured results honestly and
distinguish local benchmark results from deployed performance.

------------------------------------------------------------------------

## 13. Testing strategy

### 13.1 Unit tests

-   URL normalisation.
-   Duplicate detection.
-   Tag and collection rules.
-   Reading status transitions.
-   Search filter construction.
-   Permission/business logic.
-   AI response validation.
-   Retry/backoff logic.

### 13.2 Integration tests

-   Registration and login.
-   OAuth callback handling.
-   Token refresh and revocation.
-   Save item transaction.
-   Duplicate URL constraint.
-   Collection membership.
-   Tag membership.
-   Search queries.
-   Job claiming and retries.
-   User data isolation.
-   Export generation.

### 13.3 Database tests

-   Use PostgreSQL-compatible integration tests.
-   Prefer Testcontainers for realistic database behaviour.
-   Test Flyway migrations from an empty database.
-   Test constraints and rollback behaviour.
-   Test concurrent save/claim operations.

### 13.4 Frontend tests

-   Registration and login forms.
-   Save URL form.
-   Duplicate save feedback.
-   Item editing.
-   Collection and tag flows.
-   Search and filtering.
-   Error and empty states.

### 13.5 Extension/mobile tests

-   Extension disconnected state.
-   Extension connected state.
-   Save current page.
-   Duplicate save.
-   API unavailable.
-   Android share intent with URL.
-   Android share intent with text plus URL.
-   Invalid or unsupported shared content.
-   Expired session.

### 13.6 Security tests

-   User A cannot read User B's item.
-   User A cannot edit/delete User B's collection.
-   A user cannot attach another user's tag.
-   Invalid/expired/revoked token is rejected.
-   OAuth state mismatch is rejected.
-   Malicious URL destinations are blocked.
-   HTML/script content is safely rendered.
-   Rate limits work.
-   Secrets are absent from logs and repository history.

------------------------------------------------------------------------

## 14. Deployment and free-tier operating model

The goal is a publicly accessible MVP with no recurring infrastructure
bill while usage stays within free-tier quotas. Free plans change and
may pause, sleep, impose quotas or discontinue features. Verify current
provider terms and limits before deployment.

### 14.1 Suggested deployment

  -----------------------------------------------------------------------
  Component               Initial choice          Role
  ----------------------- ----------------------- -----------------------
  Web frontend            Cloudflare Pages        Static React hosting

  Backend                 Render free web service Spring Boot API

  Database                Neon Free               PostgreSQL

  Authentication          Spring Security in      Account/session
                          backend                 management

  OAuth providers         Google and GitHub       External identity
                          developer apps          

  AI                      Gemini API free tier or Optional AI
                          local Ollama            

  Source control          GitHub                  Repository

  CI/CD                   GitHub Actions          Build/test/deploy
                                                  workflow

  Android development     Android Studio          Build and test APK
  -----------------------------------------------------------------------

### 14.2 Hosting caveats

-   Render free services may sleep after inactivity and have cold
    starts.
-   Neon free compute has usage and storage limits and may suspend or
    scale down according to plan rules.
-   Gemini API free quotas and data-use terms are model- and
    region-dependent.
-   GitHub Actions usage depends on repository visibility and current
    plan allowances.
-   Cloudflare Pages limits and build quotas may change.
-   A custom domain is not required for the initial demo.
-   Play Store publication requires a developer registration fee;
    therefore, Play Store distribution is not zero-cost.
-   A free-tier deployment is suitable for a portfolio MVP, not a
    guaranteed production SLA.

### 14.3 Environment configuration

Use environment variables/secrets for: - Database URL, username and
password. - JWT signing key. - OAuth client IDs and secrets. -
Encryption key for provider tokens. - AI provider key. - CORS allowed
origins. - Application base URL. - Email provider credentials if email
is introduced.

Provide a `.env.example` containing placeholder names only. Never commit
actual credentials.

### 14.4 Environments

-   Local development.
-   Automated test environment.
-   Public demo/staging deployment.
-   Production-like deployment only when operational requirements and
    budget support it.

------------------------------------------------------------------------

## 15. Product design and experience principles

### 15.1 Visual direction

-   Calm, minimal and content-first.
-   Strong typography and readable metadata.
-   Avoid excessive gradients, decorative cards and dashboard clutter.
-   Light and dark themes.
-   Responsive desktop and mobile layouts.
-   Consistent spacing, icons and component behaviour.
-   Thumbnails should support recognition without overwhelming the
    library.

### 15.2 Key UX principles

-   Saving is the primary action and should be immediately accessible.
-   A user can save without choosing tags or a collection.
-   Metadata processing should never block capture.
-   Every asynchronous action should have a visible state.
-   Errors should explain what the user can do next.
-   Search should be accessible from every main screen.
-   Destructive actions require confirmation or undo.
-   Original source links should always be easy to access.
-   Users should understand what is private and what is sent to third
    parties.

### 15.3 Required interface states

Every major screen should define: - Initial/loading state. - Populated
state. - Empty state. - Error state. - Offline/network failure state
where relevant. - Permission-denied state. - Processing state. - Success
feedback. - Disabled/unavailable integration state.

------------------------------------------------------------------------

## 16. MVP scope and release plan

### Release 0 --- Technical foundation

-   Repository setup.
-   Spring Boot application.
-   PostgreSQL connection.
-   Flyway.
-   Health endpoint.
-   Basic CI build/test.
-   React application shell.
-   Local Docker development setup.

**Exit condition:** Application starts locally, migrations run and CI
passes.

### Release 1 --- Private library

-   Email/password authentication.
-   User profile.
-   Save URL.
-   Metadata extraction.
-   Inbox.
-   Item detail.
-   Edit/delete.
-   Collections.
-   Tags.
-   Notes.
-   Search and filters.
-   Duplicate detection.

**Exit condition:** A user can create an account and manage a useful
private library.

### Release 2 --- Capture everywhere

-   Chrome extension.
-   Extension account connection.
-   Android share-to-save.
-   Capture status feedback.
-   Retry handling.
-   GitHub and YouTube metadata enrichment where API access permits.

**Exit condition:** A user can save from the browser and Android share
menu into the same library.

### Release 3 --- AI assistance

-   AI preference and consent.
-   Summaries.
-   Key takeaways.
-   Tag suggestions.
-   Summary caching.
-   Usage limits and error handling.

**Exit condition:** AI enhances selected saved resources but is not
required for core use.

### Release 4 --- Public beta quality

-   OAuth sign-in.
-   Password reset and email verification.
-   Data export.
-   Account deletion.
-   Security testing.
-   Integration testing.
-   Performance testing.
-   Logging/monitoring.
-   Privacy policy and terms.
-   Public deployment.
-   User feedback and bug fixes.

**Exit condition:** A small group can use the service without developer
intervention for normal flows.

### Later releases

-   Semantic search and RAG.
-   PDF uploads.
-   Browser bookmark import.
-   Weekly digest.
-   Advanced annotations.
-   More providers.
-   iOS support.
-   Public API.
-   More robust paid hosting if adoption warrants it.

------------------------------------------------------------------------

## 17. Acceptance criteria

The initial public beta is acceptable when all of the following are
true:

### Account and security

-   A new user can register and sign in.
-   A returning user can sign in and sign out.
-   Google/GitHub OAuth works if enabled.
-   Expired and revoked sessions are rejected.
-   Passwords and provider credentials are never stored in plaintext.
-   User data is isolated.

### Saving

-   A user can save a valid URL from the web application.
-   A user can save the current page through the Chrome extension.
-   A user can save a shared URL from Android.
-   Duplicate saves are handled predictably.
-   A save succeeds even when metadata extraction fails.
-   Processing status is visible.

### Organisation

-   A user can create, edit and delete collections.
-   A user can create and manage tags.
-   An item can belong to multiple collections.
-   A user can add and edit notes.
-   A user can star, archive and delete items.

### Retrieval

-   A user can search their own library.
-   Filters and pagination work.
-   Search never exposes another user's data.
-   Original links open correctly.

### AI and integrations

-   AI can be disabled.
-   AI processing is clearly disclosed.
-   Provider failures do not break the library.
-   Integrations can be disconnected.
-   Disconnecting a provider does not delete previously saved links.

### Operations

-   The application is deployed at a public URL.
-   Database migrations are reproducible.
-   Automated tests run in CI.
-   Logs do not expose secrets.
-   Critical errors are visible to maintainers.
-   The project has setup and deployment documentation.

------------------------------------------------------------------------

## 18. Analytics and product success metrics

Track only what is necessary and disclose analytics appropriately.

Useful aggregate metrics: - New registrations. - Weekly active users. -
Items saved per active user. - Capture success rate by surface. -
Duplicate-save rate. - Metadata extraction completion rate. - Median and
p95 processing time. - Search usage and zero-result rate. -
Collection/tag usage. - AI feature usage and failure rate. - Extension
connection rate. - Android share-save completion rate. - User retention.

Do not collect full saved URLs, notes, page text or private content in
third-party analytics. Prefer aggregate, privacy-conscious events.

### Initial product success signals

-   Users successfully save from at least two surfaces.
-   Users return to retrieve saved resources.
-   Search is used to find older items.
-   Users create collections or tags.
-   Metadata failures do not cause users to lose saved links.
-   A small group of external testers can use the product without
    assistance.

------------------------------------------------------------------------

## 19. Risks and mitigations

  -----------------------------------------------------------------------
  Risk                                Mitigation
  ----------------------------------- -----------------------------------
  External sites block extraction     Save URL first; extraction is
                                      best-effort

  Provider APIs change or become paid Keep provider adapters isolated;
                                      support URL-only capture

  Free hosting sleeps                 Clearly communicate cold starts;
                                      use health checks without abusing
                                      free limits

  AI quota exhausted                  AI is optional; cache outputs;
                                      provide non-AI core experience

  Private content leaks through       Share only verified public
  shared cache                        metadata; keep user content
                                      separate

  URL fetcher SSRF                    Validate schemes, DNS, IP ranges,
                                      redirects and response limits

  OAuth account-linking vulnerability Require verified identity and
                                      explicit linking flow

  Duplicate processing                Unique constraints, idempotency and
                                      atomic job claims

  Scope grows too large               Release in milestones; protect MVP
                                      scope

  Low adoption                        Test with real users early and
                                      prioritise capture friction

  Search becomes slow                 Measure query plans and index
                                      before adding a separate search
                                      engine

  Mobile/extension session complexity Use separate revocable client
                                      credentials and secure storage
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 20. Repository and documentation expectations

Suggested repository layout:

``` text
tabzero/
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/
│   ├── src/
│   └── package.json
├── extension/
│   ├── manifest.json
│   └── src/
├── mobile/
│   └── android application source
├── infra/
│   ├── docker-compose.yml
│   └── deployment/
├── docs/
│   ├── architecture.md
│   ├── database-schema.md
│   ├── api.md
│   ├── security.md
│   └── decisions/
├── .github/
│   └── workflows/
├── .env.example
├── product.md
└── README.md
```

The README should contain: - Product overview. - Screenshots. - Feature
list. - Live web URL. - API documentation URL. - Architecture diagram. -
Technology stack. - Local setup instructions. - Environment variables. -
Test instructions. - Deployment instructions. - Known limitations. -
Roadmap. - Security/privacy notes.

Maintain architecture decision records for important decisions such
as: - Modular monolith vs microservices. - PostgreSQL full-text search
vs separate search service. - Custom authentication vs managed
authentication. - PostgreSQL-backed jobs vs external message broker. -
Shared content metadata vs per-user extraction. - AI provider and
privacy model.

------------------------------------------------------------------------

## 21. Final product definition

TabZero is a private, cross-platform personal internet memory. It
captures useful links and resources from the web, browser and mobile
share menu, enriches them with available metadata, and organises them
into a searchable personal library.

Its core value is not the number of integrations or AI features. Its
core value is reducing the gap between **finding something useful** and
**being able to find it again**.

The product should be: - Fast to capture into. - Easy to organise. -
Reliable when external services fail. - Private by default. - Searchable
without AI. - Enhanced, but never dependent, on AI. - Accessible from
web, browser and mobile. - Built on a maintainable Java/Spring Boot and
PostgreSQL backend.

**Product tagline:** *Everything worth remembering, in one place.*

**MVP definition:** A secure web application with a private searchable
library, URL capture, metadata extraction, collections, tags, notes, and
a Chrome extension. Android share capture, provider-specific enrichment
and AI follow in subsequent releases.

**Implementation rule:** This document defines the intended product.
Build in release order, verify each feature against acceptance criteria,
and never represent a planned feature as implemented until it has been
tested.
