import { App as AntdApp, ConfigProvider } from "antd";
import type { Metadata, Viewport } from "next";
import { AntdRegistry } from "@ant-design/nextjs-registry";
import enUS from "antd/locale/en_US";
import "./normalize.css";
import "./responsive.css";
import "@fortawesome/fontawesome-svg-core/styles.css"; // import Font Awesome CSS
import { config } from "@fortawesome/fontawesome-svg-core";
config.autoAddCss = false; // Tell Font Awesome to skip adding the CSS automatically since it's being imported above


export const metadata: Metadata = {
  title: "M25W7497 瀋普銘",
  description: "M25W7497 瀋普銘 Enterprise Web Application Development Platform",
};

export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
  maximumScale: 1,
  userScalable: false,
  themeColor: [
    { media: "(prefers-color-scheme: light)", color: "#1890ff" },
    { media: "(prefers-color-scheme: dark)", color: "#177ddc" },
  ],
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body>
          <AntdRegistry>
            <ConfigProvider locale={enUS}>
              <AntdApp>{children}</AntdApp>
            </ConfigProvider>
          </AntdRegistry>
      </body>
    </html>
  );
}
