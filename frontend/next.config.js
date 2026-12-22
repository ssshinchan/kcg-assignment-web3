/** @type {import('next').NextConfig} */

//Backend service address, defaults to BACKEND_URL from .env.local (see README)
//Missing this variable causes Next.js to generate "undefined/..." rewrite rules and report Invalid rewrites found
const backendUrl = (process.env.BACKEND_URL || "http://localhost:8848").replace(
  /\/+$/,
  ""
);
if (!process.env.BACKEND_URL) {
  console.warn(
    `[next.config] BACKEND_URL not configured, falling back to ${backendUrl}, please check .env.local`
  );
}

const nextConfig = {
  //Proxy redirect to backend service
  async rewrites() {
    return {
      fallback: [
        {
          source: "/api/system/user",
          destination: `${backendUrl}/system/user/`,
        },
        {
          source: "/api/:path*",
          destination: `${backendUrl}/:path*`,
        },
      ],
    };
  },
  images: {
    dangerouslyAllowSVG: true,
    contentSecurityPolicy: "default-src 'self'; script-src 'none'; sandbox;",
    remotePatterns: [
      {
        protocol: "https",
        hostname: "img.shields.io",
        port: "",
        pathname: "/**",
      },
    ],
  },
};

module.exports = nextConfig;
