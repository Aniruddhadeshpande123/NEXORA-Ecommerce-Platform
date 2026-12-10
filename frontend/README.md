# NEXORA Frontend — Stage 1

React storefront for NEXORA: homepage, product browsing, search, categories and a working cart state.

## Run it

You need **Node.js 18 or newer** (check with `node -v`).

```bash
cd nexora-frontend
npm install        # downloads React, React Router, Axios, react-icons, Vite
npm run dev        # starts the dev server
```

Open **http://localhost:5173**.

The Spring Boot backend is not needed yet. When the API at `http://localhost:8080/api` cannot be reached, `src/api/productService.js` uses the sample data in `src/data/mockData.js`.

## Test checklist

1. The home page shows the hero banner, 6 categories and featured products.
2. Click **Add to cart**. The button turns green ("Added") and the cart badge number goes up.
3. Refresh the page. The badge keeps its number, because the cart is saved in localStorage.
4. Search for `orbit`. The URL becomes `/products?search=orbit` and 3 phones appear.
5. Click a category chip or tile. The list filters. Try **Sort by → Price: low to high**.
6. Make the browser narrow, or use DevTools → device toolbar. A hamburger menu appears and the grid switches to 2 columns.

## Folder structure

```
src/
├── main.jsx            Entry point: Router + CartProvider + global CSS
├── App.jsx             All routes (pages) of the site
├── api/                Axios client + service functions (one place for HTTP calls)
├── context/            CartContext: global cart state with useReducer
├── data/               Mock data used until the backend is ready
├── utils/              Small helpers (price formatting, category icons)
├── styles/             Design tokens (variables.css) + global styles
├── components/
│   ├── layout/         Layout, Navbar, Footer (shared by every page)
│   ├── common/         Logo, SearchBar, RatingStars, ProductImage
│   ├── home/           HeroSection, CategoryGrid
│   └── product/        ProductCard, ProductGrid
└── pages/              One folder per page (HomePage, ProductsPage, ...)
```

Each component has its own folder with a `.jsx` file (structure and logic) and a `.css` file (styles).

## Adding real product photos

Put images in `public/images/products/` and set `imageUrl: '/images/products/your-file.jpg'` in `mockData.js`. Later, the backend will supply `imageUrl`. If an image is missing or fails to load, a styled placeholder is shown automatically.

## Coming next

- Stage 2 — Product details page + full Cart page (update quantity, remove items, totals)
- Stage 3 — Login and Registration (forms, validation, JWT with Spring Boot)
- Stage 4 — Admin dashboard (stats, product CRUD table and forms)
