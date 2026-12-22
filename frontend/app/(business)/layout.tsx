"use client";
import dynamic from "next/dynamic";
import {
  ChromeFilled,
  ExclamationCircleFilled,
  GithubOutlined,
  HomeOutlined,
  LogoutOutlined,
  MenuOutlined,
  QuestionCircleFilled,
  SearchOutlined,
  UserOutlined,
  FullscreenOutlined,
  FullscreenExitOutlined,
} from "@ant-design/icons";
import { ProConfigProvider, ProLayout } from "@ant-design/pro-components";
import type { ProLayoutProps } from "@ant-design/pro-components";
import { Dropdown, Select, MenuProps, Modal, Tooltip, Input, Button, ConfigProvider, Spin } from "antd";
import type { SelectProps } from "antd";
import { deleteCookie, getCookie } from "cookies-next";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useEffect, useState, useRef } from "react";
import { IconMap, RouteInfo, UserInfo } from "../_modules/definies";
import HeaderNotice from "./_components/HeaderNotice";
import "./styles.css";

import {
  displayModeIsDark,
  fetchApi,
  watchDarkModeChange,
} from "../_modules/func";

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  const { push } = useRouter();

  const redirectToLogin = () => {
    push("/login");
  };

  // Render a stable initial theme on the server and client; read browser preference after mount.
  const [isDark, setIsDark] = useState<boolean>(false);
  const [isMounted, setIsMounted] = useState(false);
  const [mounted, setMounted] = useState(false);

  // Check login status, redirect to login page if invalid
  useEffect(() => {
    setIsMounted(true);
    setMounted(true);
    const token = getCookie("token");

    if (!token) {
      redirectToLogin();
      return;
    }
    getProfile();

    setIsDark(displayModeIsDark());
    const unsubscribe = watchDarkModeChange((matches: boolean) => {
      setIsDark(matches);
    });

    // Click outside search area to hide search box
    document.addEventListener("click", hideSearchInput);

    return () => {
      unsubscribe();
      document.removeEventListener("click", hideSearchInput);
    };
  }, []);

  // Search button area reference
  const searchRef = useRef<HTMLDivElement>(null);

  // Click outside search button area to hide search box
  const hideSearchInput = (e: any) => {
    if (searchRef.current && !searchRef.current.contains(e.target)) {
      // Close search box
      setShowSearch(false);
      // Clear search list data
      setSearchListData([]);
    }
  };

  // Whether to show search box
  const [showSearch, setShowSearch] = useState(false);

  // Whether to show logout dialog
  const [isLogoutShow, setIsLogoutShow] = useState(false);
  // Whether loading
  const [confirmLoading, setConfirmLoading] = useState(false);

  // User dropdown menu click action
  const onActionClick: MenuProps["onClick"] = ({ key }) => {
    if (key === "logout") {
      setIsLogoutShow(true);
    } else if (key === "profile") {
      push("/user/profile");
    }
  };

  // User nickname
  const [userInfo, setUserInfo] = useState({
    nickName: "Monrtnon",
    avatar: "/avatar1.jpeg",
  } as UserInfo);

  // Get user info
  const getProfile = async () => {
    const data = await fetchApi("/api/getInfo", push);

    if (data !== undefined) {
      const userInfo: UserInfo = {
        nickName: data.user.nickName,
        avatar:
          data.user.avatar === ""
            ? data.user.sex === "1"
              ? "/avatar1.jpeg"
              : "/avatar0.jpeg"
            : "/api" + data.user.avatar,
      };

      setUserInfo(userInfo);
    }
  };

  // Cached menu data
  const [menuData, setMenuData] = useState<any[]>([]);

  // Get menu
  const getRoutes = async () => {
    const body = await fetchApi("/api/getRouters", push);
    const rootChildren: Array<RouteInfo> = new Array<RouteInfo>();
    // Menu list for search
    const searchMenuList: any[] = [];

    const indexRoute: RouteInfo = {
      path: "/home",
      name: "Home",
      icon: <HomeOutlined />,
    };

    searchMenuList.push({
      value: indexRoute.path,
      text: indexRoute.name,
    });

    rootChildren.push(indexRoute);

    if (body.data && body.data.length > 0) {
      body.data.forEach((menu: any) => {
        const route: RouteInfo = {
          path: menu.path,
          name: menu.meta.title,
          icon:
            menu.meta.icon !== null ? (
              IconMap[menu.meta.icon.replace(/-/g, "") as "system"]
            ) : (
              <MenuOutlined />
            ),
        };

        if (menu.children && menu.children.length > 0) {
          getSubMenu(
            route,
            menu.children,
            route.name,
            route.path,
            searchMenuList
          );
        }
        rootChildren.push(route);
      });
    }

    const github: RouteInfo = {
      path: "https://github.com/ssshinchan/kcg-assignment-web3",
      name: "Github",
      icon: <GithubOutlined />,
    };

    rootChildren.push(github);

    setMenuData(searchMenuList);
    return rootChildren;
  };

  const getSubMenu = (
    parent: RouteInfo,
    menuChildren: any,
    parentName: any,
    parentPath: any,
    searchMenuList: any[]
  ) => {
    const routeChildren: Array<RouteInfo> = new Array<RouteInfo>();
    menuChildren.forEach((menu: any) => {
      const route: RouteInfo = {
        path: menu.path,
        name: menu.meta.title,
        icon:
          menu.meta.icon !== null ? (
            IconMap[menu.meta.icon.replace(/-/g, "") as "system"]
          ) : (
            <MenuOutlined />
          ),
      };
      routeChildren.push(route);

      if (menu.children && menu.children.length > 0) {
        getSubMenu(
          route,
          menu.children,
          parentName + " > " + route.name,
          parentPath + "/" + route.path,
          searchMenuList
        );
      } else {
        searchMenuList.push({
          text: parentName + " > " + menu.meta.title,
          value: parentPath + "/" + route.path,
        });
      }
    });

    parent.routes = routeChildren;
  };

  // Logout
  const logout = async () => {
    setConfirmLoading(true);
    const data = await fetchApi("/api/logout", push, {
      method: "POST",
    });

    if (data.code == 200) {
      deleteCookie("token");
      redirectToLogin();
      setIsLogoutShow(false);
      setConfirmLoading(false);
    }
  };

  // Default current page is home
  const pathName = usePathname();
  const [pathname, setPathname] = useState(pathName);

  useEffect(() => {
    setPathname(pathName);
  }, [pathName]);

  // Search data
  const [searchListData, setSearchListData] = useState<SelectProps["options"]>(
    []
  );

  // Handle search
  const handleSearch = (newValue: string) => {
    if (newValue === "") {
      return;
    }

    setSearchListData(menuData.filter((item) => item.text.includes(newValue)));
  };

  // Click to select search result
  const handleSearchChange = (path: string) => {
    setPathname(path || "/index");
    push(path);
  };

  // Whether page is fullscreen
  const [isFullscreen, setIsFullscreen] = useState(false);

  // Open fullscreen
  const openFullscreen = () => {
    const element = document.documentElement as HTMLElement & {
      mozRequestFullScreen?: () => Promise<void> | void;
      webkitRequestFullScreen?: () => Promise<void> | void;
    };
    if (element.requestFullscreen) {
      void element.requestFullscreen();
    } else if (element.mozRequestFullScreen) {
      element.mozRequestFullScreen();
    } else if (element.webkitRequestFullScreen) {
      element.webkitRequestFullScreen();
    }

    setIsFullscreen(true);
  };

  // Close fullscreen
  const closeFullscreen = () => {
    const fullscreenDocument = document as Document & {
      mozCancelFullScreen?: () => Promise<void> | void;
      webkitExitFullscreen?: () => Promise<void> | void;
    };
    if (fullscreenDocument.exitFullscreen) {
      void fullscreenDocument.exitFullscreen();
    } else if (fullscreenDocument.mozCancelFullScreen) {
      fullscreenDocument.mozCancelFullScreen();
    } else if (fullscreenDocument.webkitExitFullscreen) {
      fullscreenDocument.webkitExitFullscreen();
    }

    setIsFullscreen(false);
  };

  return (
    <ProConfigProvider dark={isDark ?? false}>
      {!mounted ? (
        <div style={{ 
          display: "flex", 
          justifyContent: "center", 
          alignItems: "center", 
          height: "100vh",
          width: "100vw"
        }}>
          <Spin size="large" />
        </div>
      ) : (
        <ProLayout
        title="M25W7497 瀋普銘"
        logo="/logo.svg"
        menu={{
          request: getRoutes,
        }}
        layout="mix"
        splitMenus={false}
        defaultCollapsed={false}
        breakpoint="md"
        onMenuHeaderClick={(e) => console.log(e)}
        menuItemRender={(item, dom) => {
          let shouldRenderIcon =
            item.pro_layout_parentKeys && item.pro_layout_parentKeys.length > 0;
          return (
            <div
              onClick={() => {
                setPathname(item.path || "/index");
              }}
            >
              <Link href={item.path !== undefined ? item.path : ""}>
                {shouldRenderIcon ? (
                  <span style={{ display: "flex", alignItems: "center" }}>
                    {item.icon}
                    <span style={{ marginLeft: "8px" }}>{dom}</span>
                  </span>
                ) : (
                  dom
                )}
              </Link>
            </div>
          );
        }}
        subMenuItemRender={(item, dom) => {
          let shouldRenderIcon =
            item.pro_layout_parentKeys && item.pro_layout_parentKeys.length > 0;
          return (
            <>
              {shouldRenderIcon ? (
                <span style={{ display: "flex", alignItems: "center" }}>
                  {item.icon}
                  <span style={{ marginLeft: "8px" }}>{dom}</span>
                </span>
              ) : (
                dom
              )}
            </>
          );
        }}
        location={{
          pathname,
        }}
        avatarProps={{
          src: mounted ? `${userInfo.avatar}` : "/avatar1.jpeg",
          size: "small",
          title: mounted ? `${userInfo.nickName}` : "Admin",
          render: (props, dom) => {
            return (
              <Dropdown
                menu={{
                  items: [
                    {
                      key: "profile",
                      icon: <UserOutlined />,
                      label: "Profile",
                    },
                    {
                      type: "divider",
                    },
                    {
                      key: "logout",
                      icon: <LogoutOutlined />,
                      label: "Logout",
                    },
                  ],
                  onClick: onActionClick,
                }}
              >
                {dom}
              </Dropdown>
            );
          },
        }}
        actionsRender={(props) => {
          // Keep the SSR and first client render identical; viewport-dependent actions
          // are only safe after the browser has mounted.
          if (!mounted || props.isMobile) return [];
          return [
            props.layout !== "side" ? (
              <div
                key="SearchOutlined"
                aria-hidden
                style={{
                  height: "100%",
                  display: "flex",
                  alignItems: "center",
                }}
                ref={searchRef}
              >
                <SearchOutlined
                  style={{
                    color: "var(--ant-primary-color)",
                    marginRight: showSearch ? 8 : 0,
                    height: "100%",
                  }}
                  onClick={() => setShowSearch(!showSearch)}
                />

                {showSearch && (
                  <Select
                    showSearch
                    autoFocus
                    style={{
                      borderRadius: 4,
                      marginInlineEnd: 12,
                      backgroundColor: "rgba(0,0,0,0.03)",
                      width: 300,
                    }}
                    suffixIcon={null}
                    placeholder="Search Menu"
                    variant="borderless"
                    filterOption={false}
                    notFoundContent={null}
                    onSearch={handleSearch}
                    onChange={handleSearchChange}
                    options={(searchListData || []).map((d) => ({
                      value: d.value,
                      label: d.text,
                    }))}
                  />
                )}
              </div>
            ) : undefined,

            isFullscreen ? (
              <FullscreenExitOutlined
                key="fullscreen"
                style={{
                  color: "var(--ant-primary-color)",
                  marginRight: showSearch ? 8 : 0,
                  height: "100%",
                }}
                onClick={closeFullscreen}
              />
            ) : (
              <FullscreenOutlined
                key="fullscreen"
                style={{
                  color: "var(--ant-primary-color)",
                  marginRight: showSearch ? 8 : 0,
                  height: "100%",
                }}
                onClick={openFullscreen}
              />
            ),

            <HeaderNotice key="header-notice" />,
          ];
        }}
        menuFooterRender={(props) => {
          if (props?.collapsed) return undefined;
          return (
            <div
              style={{
                textAlign: "center",
                paddingBlockStart: 12,
              }}
            >
              <div>©2026 M25W7497 瀋普銘.</div>
            </div>
          );
        }}
      >
        <Modal
          title={
            <>
              <ExclamationCircleFilled style={{ color: "#faad14" }} /> Confirm
            </>
          }
          open={isLogoutShow}
          onOk={logout}
          onCancel={() => setIsLogoutShow(false)}
          confirmLoading={confirmLoading}
        >
        Are you sure you want to log out?
        </Modal>
        {children}
      </ProLayout>
      )}
    </ProConfigProvider>
  );
}
