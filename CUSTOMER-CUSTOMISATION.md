# Customer customisation workflow

This branch (`kc-master-template`) is the preserved starting template for future customer editions. The original `main` branch remains the KC TOOLS VENTURES edition.

## Important separation rule

- Never edit the original `main` branch when preparing a customer edition.
- Create a new branch for each customer from `kc-master-template` (example: `customer-abc-enterprises`).
- Change only that customer's company name, logo, address, phone, email, receipt footer, colours, app title, package/application identity and launcher icon in that customer branch.
- Build and deploy that customer's website and Android APK separately.
- Do not reuse a customer's receipt storage or backup with another customer. Each separately installed app keeps its own local receipt data; if multiple editions share the same browser origin or app package, change the deployment URL and Android application ID to avoid collisions.

## Current company details in the template

The starting template contains a Company branding settings panel. On a customer-specific copy, it can change the company name, address, phone, email, logo and receipt colours; those settings are saved in that browser/app's local storage. The same branding is used on the receipt, print/PDF layout, JPEG export, sharing text and page title. The Android launcher icon, Android app label, package ID and web manifest still need separate source/build changes for each customer APK.

## Before delivery to a customer

1. Confirm the customer's exact business name, logo, address, phone, email, preferred colours and footer wording.
2. Create a new customer branch from `kc-master-template`.
3. Replace branding consistently in the web app, PDF/print output, JPEG output, web manifest, Android launcher icon and Android app label.
4. Give the customer a distinct web deployment and Android application ID/package name.
5. Build and test the customer's APK and website, including PDF, JPEG, history, backup/restore and offline behaviour.
6. Keep the customer branch and deployment separate from the owner's original app and all other customer editions.

## Data and ownership note

Receipt history is stored locally on each device/browser. It is not automatically synchronised across devices. The owner should retain control of the master source and transfer source-code ownership only if an exclusive sale is agreed in writing.
