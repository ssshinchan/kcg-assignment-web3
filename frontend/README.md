# Enterprise Web Application Development Platform - Frontend

## Overview

![Static Badge](https://img.shields.io/badge/React-18.2.0-%236EB6FF) ![Static Badge](https://img.shields.io/badge/NextJS-14.1.0-%2349D49D) ![Static Badge](https://img.shields.io/badge/AntD-5.13.1-%23FFA94D) ![Static Badge](https://img.shields.io/badge/AntD%20ProComponents-2.6.48-%23E94F87)

![Static Badge](https://img.shields.io/badge/ESLint-PASS-green)

This is the frontend for an enterprise-level web application development platform, built with React and enhanced with Ant Design and Ant Design ProComponents.

## Tech Stack

| Category | Technology |
|----------|------------|
| Framework | [Next.js 14](https://nextjs.org/) (App Router) |
| UI Components | [Ant Design 5](https://ant.design/) |
| Advanced Components | [Ant Design ProComponents](https://procomponents.ant.design/) |
| Icons | [Font Awesome](https://fontawesome.com/) |
| Cookie Management | [cookies-next](https://github.com/andreizanik/cookies-next) |
| Encryption | [JSEncrypt](https://github.com/travist/jsencrypt) |
| Rich Text Editor | [ReactQuill](https://github.com/zenoamaro/react-quill) |
| Loading Spinners | [react-spinners](https://www.davidhu.io/react-spinners/) |
| Number Animations | [react-countup](https://github.com/glennreyes/react-countup) |
| Charts | [react-chartjs-2](https://react-chartjs-2.js.org/) |
| Gauge Components | [react-d3-speedometer](https://github.com/palerdot/react-d3-speedometer) |

## Prerequisites

- Node.js 18.17 or later
- npm or yarn

## Getting Started

### Installation

Install dependencies:

```bash
npm install
```

### Environment Configuration

1. Create a `.env.local` file in the project root
2. Configure the backend URL:

```bash
BACKEND_URL=http://localhost:8848
```

> **Note**: If `BACKEND_URL` is not set, the application will fall back to `http://localhost:8848` and display a warning in the console.

### Development

Start the development server:

```bash
npm run dev
```

Open [http://localhost:3000](http://localhost:3000) in your browser.

### Production Build

Build for production:

```bash
npm run build
```

Start the production server:

```bash
npm run start
```

### Linting

Run ESLint to check code quality:

```bash
npm run lint
```

Type check without emitting files:

```bash
npx tsc --noEmit
```

## Project Structure

```
frontend/
├── app/                    # Next.js App Router pages
│   ├── (business)/         # Authenticated application shell
│   ├── login/              # Login page
│   └── _modules/           # Shared modules and utilities
├── public/                 # Static assets
├── next.config.js          # Next.js configuration
├── tsconfig.json           # TypeScript configuration
└── package.json            # Dependencies and scripts
```

## Features

- 🔐 JWT-based authentication with Redis session storage
- 🎨 Dynamic theming with dark mode support
- 📊 Dynamic menu generation from backend API
- 🌐 API proxy configuration for seamless backend integration
- 📱 Responsive design for various screen sizes

## License

This project is proprietary software.
