"use client";
import { LockOutlined, UserOutlined } from "@ant-design/icons";
import {
  LoginFormPage,
  ProConfigProvider,
  ProFormCheckbox,
  ProFormText,
} from "@ant-design/pro-components";
import { App, Divider, Spin, theme } from "antd";
import type { ConfigProviderProps } from "antd";
import { setCookie, getCookie, deleteCookie } from "cookies-next";
import { useRouter } from "next/navigation";

import type { ProFormInstance } from "@ant-design/pro-components";

import Image from "next/image";

import { useEffect, useState, useRef } from "react";
import { LoginReq } from "../_modules/definies";
import {
  encrypt,
  decrypt,
  displayModeIsDark,
  watchDarkModeChange,
} from "../_modules/func";

type Captcha = {
  img: string;
  uuid: string;
};

//cookies key for remembered username
const cookie_username_key = "ems_username";
//cookies key for remembered password
const cookie_password_key = "ems_password";

//Light background image
const backgroudLight = "/login-background.jpg";
//Dark background image
const backgroundDark = "/login-background.jpg";

export default function Login() {
  //Captcha data
  const [captcha, setCaptcha] = useState({} as Captcha);
  //Whether to show captcha input
  const [showCaptcha, setShowCaptcha] = useState(false);
  //Captcha loading state
  const [isLoadingImg, setIsLoadingImg] = useState(true);

  //Get captcha
  const getCaptcha = async () => {
    try {
      const response = await fetch("/api/captchaImage");
      if (response.ok) {
        const data = await response.json();

        setShowCaptcha(data.captchaEnabled);

        if (data.captchaEnabled) {
          const imagePrefix = "data:image/gif;base64,";

          const captchaData: Captcha = {
            img: imagePrefix + data.img,
            uuid: data.uuid,
          };

          setCaptcha(captchaData);
          setIsLoadingImg(false);
        }
      } else {
      }
    } catch (error) {
    } finally {
    }
  };

  //Dark mode
  const [isDark, setIsDark] = useState(false);
  //Background image
  const [background, setBackground] = useState(backgroudLight);

  const [currentYear, setCurrentYear] = useState<number | null>(null);

  useEffect(() => {
    setCurrentYear(new Date().getFullYear());
    getCaptcha();
    readUserNamePassword();
    setIsDark(displayModeIsDark());
    setBackground(displayModeIsDark() ? backgroundDark : backgroudLight);
    const unsubscribe = watchDarkModeChange((matches: boolean) => {
      setIsDark(matches);
      setBackground(matches ? backgroundDark : backgroudLight);
    });
    return () => {
      unsubscribe();
    };
  }, []);

  const router = useRouter();
  const { message } = App.useApp();

  //Submit login
  const userLogin = async (values: any) => {
    const loginData: LoginReq = {
      username: values.username,
      password: values.password,
      code: values.code,
      uuid: captcha.uuid,
    };

    //Whether to remember password
    const autoLogin = values.autoLogin;

    try {
      const response = await fetch("/api/login", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(loginData),
        credentials: "include",
      });

      //Get response
      if (response.ok) {
        const data = await response.json();

        //Login successful
        if (data.code == 200) {
          message.success("Login successful");

          setCookie("token", data.token);

          //Remember password
          if (autoLogin) {
            rememberUserNamePassword(values.username, values.password);
          } else {
            removeUserNamePassword();
          }

          // Use setTimeout to ensure cookie write completes
          setTimeout(() => {
            window.location.href = "/home";
          }, 100);
        } else {
          message.open({
            type: "error",
            content: data.msg,
          });

          //Error, auto refresh captcha
          getCaptcha();
        }
      } else {
        const data = await response.json();

        message.open({
          type: "error",
          content: data.msg,
        });
      }
    } catch (error) {
      console.log("error:", error);
      message.open({
        type: "error",
        content: "Login error, please try again",
      });
    } finally {
    }
  };

  //Remember username and password to cookie
  const rememberUserNamePassword = (username: string, password: string) => {
    setCookie(cookie_username_key, encrypt(username));
    setCookie(cookie_password_key, encrypt(password));
  };

  //Remove username and password from cookie
  const removeUserNamePassword = () => {
    deleteCookie(cookie_username_key);
    deleteCookie(cookie_password_key);
  };

  const loginFormRef = useRef<ProFormInstance>();

  //Read username and password from cookie and fill the form
  const readUserNamePassword = () => {
    const username = getCookie(cookie_username_key);
    const password = getCookie(cookie_password_key);

    if (username !== undefined && password !== undefined) {
      if (loginFormRef) {
        loginFormRef.current?.setFieldsValue({
          username: decrypt(username),
          password: decrypt(password),
          autoLogin: true,
        });
      }
    }
  };

  const { token } = theme.useToken();

  return (
    <ProConfigProvider dark={isDark}>
      <div
        style={{
          backgroundColor: "white",
          height: "100dvh",
          minHeight: "100vh",
          width: "100%",
          overflowX: "hidden",
          overflowY: "auto",
        }}
      >
        <LoginFormPage
          formRef={loginFormRef}
          backgroundImageUrl={background}
          logo="/logo.svg"
          title={(<span>Development Platform</span>) as any}
          containerStyle={{
            backgroundColor: isDark ? "rgba(0,0,0,0.85)" : "rgba(255,255,255,0.95)",
            maxWidth: "100%",
            padding: "0 16px",
          }}
          actions={
            <div
              style={{
                display: "flex",
                justifyContent: "center",
                alignItems: "center",
              }}
            >
              <p style={{ color: "rgba(255,255,255,.6)" }}>
                ©{currentYear ?? ""} M25W7497 瀋普銘.
              </p>
            </div>
          }
          onFinish={userLogin}
        >
          <Divider>Login with Credentials</Divider>
          <>
            <ProFormText
              name="username"
              fieldProps={{
                size: "large",
                prefix: (
                  <UserOutlined
                    style={{
                      color: token.colorText,
                    }}
                    className={"prefixIcon"}
                  />
                ),
              }}
              placeholder={"Username"}
              rules={[
                {
                  required: true,
                  message: "Username cannot be empty",
                },
              ]}
            />
            <ProFormText.Password
              name="password"
              fieldProps={{
                size: "large",
                prefix: (
                  <LockOutlined
                    style={{
                      color: token.colorText,
                    }}
                    className={"prefixIcon"}
                  />
                ),
              }}
              placeholder={"Password"}
              rules={[
                {
                  required: true,
                  message: "Password cannot be empty",
                },
              ]}
            />
            {showCaptcha && (
              <div
                style={{
                  display: "flex",
                  justifyContent: "center",
                  flexDirection: "row",
                  flexWrap: "wrap",
                  gap: "8px",
                }}
              >
                <div style={{ flex: "1 1 auto", minWidth: "120px" }}>
                  <ProFormText
                    name="code"
                    fieldProps={{
                      size: "large",
                      prefix: (
                        <UserOutlined
                          style={{
                            color: token.colorText,
                          }}
                          className={"prefixIcon"}
                        />
                      ),
                    }}
                    placeholder={"Verification Code"}
                    rules={[
                      {
                        required: true,
                        message: "Verification code cannot be empty",
                      },
                    ]}
                  />
                </div>

                <div style={{ flex: "0 0 auto", display: "flex", alignItems: "center" }}>
                  <Spin spinning={isLoadingImg}>
                    {captcha.img === undefined ? (
                      <div style={{ width: 80, height: 40 }}></div>
                    ) : (
                      <Image
                        src={captcha.img}
                        width={80}
                        height={40}
                        alt="captcha"
                        onClick={getCaptcha}
                        style={{ cursor: "pointer" }}
                      />
                    )}
                  </Spin>
                </div>
              </div>
            )}
          </>
          <div
            style={{
              marginBlockEnd: 24,
            }}
          >
            <ProFormCheckbox noStyle name="autoLogin">
              Remember Me
            </ProFormCheckbox>
          </div>
        </LoginFormPage>
      </div>
    </ProConfigProvider>
  );
}
