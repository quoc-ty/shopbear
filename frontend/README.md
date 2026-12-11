# ShopBear Frontend

ShopBear's frontend is a standalone React 19 application built with Vite 8 and JavaScript. The app currently renders a minimal ShopBear home page; product pages, routing, and backend integration have not been implemented.

## Requirements

- Node.js compatible with the installed Vite version
- npm

## Development

From this directory:

```sh
npm install
npm run dev
```

Vite serves the app at `http://localhost:5173` by default. Available scripts:

| Command | Purpose |
|---|---|
| `npm run dev` | Start the development server with HMR |
| `npm run build` | Create a production build in `dist/` |
| `npm run lint` | Run ESLint |
| `npm run preview` | Preview the production build locally |

## Source layout

```text
src/
├── components/   # reusable UI components (for example, SiteHeader)
├── hooks/        # reusable React hooks
├── pages/        # route-level screens (HomePage)
├── services/     # external service clients and API configuration
├── styles/       # reset, design tokens, global and page styles
├── assets/       # imported images and other source assets
├── App.jsx       # application root; selects the current page
└── main.jsx      # React entry point and global stylesheet imports
```

As features are implemented, grow the source by business area (`features/auth`, `features/catalog`, `features/cart`, `features/orders`) and keep generic UI and API utilities reusable. See [`../document/architecture-and-usage.md`](../document/architecture-and-usage.md) for the repository architecture and local backend details.

## Backend API

The user service exposes auth endpoints at `http://localhost:8081` during local development. `src/services/api.js` provides this default API base URL and supports overriding it with `VITE_API_BASE_URL`; the app does not yet call backend endpoints and Vite has no API proxy. Never put server secrets in `VITE_*` values because they are included in browser assets.
