"use client";

import { UserDetailInfo } from "@/app/_modules/definies";
import {
  PageContainer,
  ProCard,
  ProDescriptions,
  ProForm,
  ProFormRadio,
  ProFormText,
} from "@ant-design/pro-components";
import { Col, Divider, Flex, message, Row, Space, Tabs, Upload, Spin } from "antd";

import type { GetProp, TabsProps, UploadProps } from "antd";

import { fetchApi } from "@/app/_modules/func";

import {
  CalendarOutlined,
  MailOutlined,
  PhoneOutlined,
  UserOutlined,
} from "@ant-design/icons";

import { faSitemap, faUsers } from "@fortawesome/free-solid-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";

import Image from "next/image";
import { useRouter } from "next/navigation";
import { useState, useEffect } from "react";

type FileType = Parameters<GetProp<UploadProps, "beforeUpload">>[0];

const getBase64 = (img: FileType, callback: (url: string) => void) => {
  const reader = new FileReader();
  reader.addEventListener("load", () => callback(reader.result as string));
  reader.readAsDataURL(img);
};

//Validate image before upload
const beforeUpload = (file: FileType) => {
  const isJpgOrPng = file.type === "image/jpeg" || file.type === "image/png";
  if (!isJpgOrPng) {
    message.error("You can only upload JPG/PNG file!");
  }
  const isLt2M = file.size / 1024 / 1024 < 2;
  if (!isLt2M) {
    message.error("Image must smaller than 2MB!");
  }
  return isJpgOrPng && isLt2M;
};

export default function Profile() {
  const [imageUrl, setImageUrl] = useState<string>();

  const { push } = useRouter();

  const [user, setUser] = useState({} as UserDetailInfo);
  const [loading, setLoading] = useState(true);

  //Get user profile
  const getProfile = async () => {
    const body = await fetchApi("/api/system/user/profile", push);
    if (body !== undefined && body.data) {
      const data = body.data;
      const userData: UserDetailInfo = {
        userName: data.userName ?? "-",
        phonenumber: data.phonenumber ?? "-",
        email: data.email ?? "-",
        deptName: data.dept?.deptName ?? "-",
        postGroup: body.postGroup ?? "-",
        roleName: data.roles?.[0]?.roleName ?? "-",
        nickName: data.nickName ?? "-",
        sex: data.sex ?? "0",
        createTime: data.createTime ?? "-",
      };

      setUser(userData);
      setImageUrl(
        data.avatar === ""
          ? userData.sex === "1"
            ? "/avatar1.jpeg"
            : "/avatar0.jpeg"
          : "/api" + data.avatar
      );
      setLoading(false);

      return userData;
    }
    setLoading(false);
  };

  useEffect(() => {
    getProfile();
  }, []);

  const handleChange: UploadProps["onChange"] = (info) => {
    if (info.file.status === "uploading") {
      return;
    }
    if (info.file.status === "done") {
      // Get this url from response in real world.
      getBase64(info.file.originFileObj as FileType, (url) => {
        setImageUrl(url);
      });
    }
  };

  //Update user basic info
  const updateProfile = async (values: any) => {
    const body = await fetchApi("/api/system/user/profile", push, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(values),
    });

    return body;
  };

  //Update user password
  const updatePassword = async (values: any) => {
    const params = {
      oldPassword: values.oldPassword,
      newPassword: values.newPassword,
    };
    const body = await fetchApi(
      `/api/system/user/profile/updatePwd?${new URLSearchParams(params)}`,
      push,
      {
        method: "PUT",
      }
    );

    return body;
  };

  const uploadAvatar = async (options: any) => {
    const formData = new FormData();
    formData.append("avatarfile", options.file);
    const body = await fetchApi("/api/system/user/profile/avatar", push, {
      method: "POST",
      body: formData,
    });
    if (body.code == 200) {
      message.success("Avatar uploaded successfully");
      setImageUrl("/api" + body.imgUrl);
    } else {
      message.error(body.msg);
    }
  };

  const executeUpdateProfile = async (values: any) => {
    const body = await updateProfile(values);
    if (body.code == 200) {
      message.success("Updated successfully");
    } else {
      message.error(body.msg);
    }
  };

  const executeUpdatePassword = async (values: any) => {
    const body = await updatePassword(values);
    if (body.code == 200) {
      message.success("Updated successfully");
    } else {
      message.error(body.msg);
    }
  };

  //Defined basic info tab page
  const items: TabsProps["items"] = [
    {
      key: "1",
      label: "Basic Info",
      children: (
        <ProForm
          labelCol={{ span: 6 }}
          wrapperCol={{ span: 14 }}
          layout="horizontal"
          submitter={{
            render: (props, doms) => {
              return (
                <Row>
                  <Col xs={24} sm={{ span: 14, offset: 4 }}>
                    <Space>{doms}</Space>
                  </Col>
                </Row>
              );
            },
          }}
          onFinish={executeUpdateProfile}
          request={getProfile}
        >
          <ProFormText
            width="md"
            name="nickName"
            label="User Nickname"
            placeholder="Enter user nickname"
            rules={[{ required: true, message: "Please enter user nickname" }]}
          />
          <ProFormText
            width="md"
            name="phonenumber"
            label="Phone"
            placeholder="Enter phone"
            rules={[{ required: true, message: "Please enter phone" }]}
          />
          <ProFormText
            name="email"
            width="md"
            label="Email"
            placeholder="Enter email"
            rules={[{ required: true, message: "Please enter email" }]}
          />
          <ProFormRadio.Group
            name="sex"
            width="md"
            label="Gender"
            options={[
              {
                label: "Male",
                value: "0",
              },
              {
                label: "Female",
                value: "1",
              },
            ]}
            rules={[{ required: true, message: "Please select gender" }]}
          />
        </ProForm>
      ),
    },
    {
      key: "2",
      label: "Change Password",
      children: (
        <ProForm<{
          oldPassword: string;
          newPassword: string;
        }>
          labelCol={{ span: 6 }}
          wrapperCol={{ span: 14 }}
          layout="horizontal"
          submitter={{
            render: (props, doms) => {
              return (
                <Row>
                  <Col xs={24} sm={{ span: 14, offset: 4 }}>
                    <Space>{doms}</Space>
                  </Col>
                </Row>
              );
            },
          }}
          onFinish={executeUpdatePassword}
        >
          <ProFormText.Password
            width="md"
            name="oldPassword"
            label="Current Password"
            placeholder="Enter current password"
            rules={[{ required: true, message: "Please enter current password" }]}
          />
          <ProFormText.Password
            width="md"
            name="newPassword"
            label="New Password"
            placeholder="Enter new password"
            rules={[{ required: true, message: "Please enter new password" }]}
          />
          <ProFormText.Password
            width="md"
            name="repeatPassword"
            label="Confirm Password"
            placeholder="Enter new password again"
            rules={[
              { required: true, message: "Please enter new password again" },
              ({ getFieldValue }) => ({
                validator(_, value) {
                  if (!value || getFieldValue("newPassword") === value) {
                    return Promise.resolve();
                  }
                  return Promise.reject(new Error("The two passwords do not match"));
                },
              }),
            ]}
          />
        </ProForm>
      ),
    },
  ];

  return (
    <PageContainer
      header={{
        title: "Profile",
        breadcrumb: {},
      }}
    >
      {loading ? (
        <div style={{ display: "flex", justifyContent: "center", alignItems: "center", height: "300px" }}>
          <Spin size="large" />
        </div>
      ) : (
        <ProCard gutter={[16, 16]} direction="column">
          <ProCard
            colSpan={{ xs: 24, sm: 10, md: 8 }}
            title="User Info"
            headerBordered
            bordered
            hoverable
          >
            <Flex justify="center" align="center">
              <div>
                <Upload
                  name="avatarfile"
                  accept=".jpg,.jpeg,.png"
                  listType="picture-circle"
                  className="avatar-uploader"
                  showUploadList={false}
                  customRequest={uploadAvatar}
                  beforeUpload={beforeUpload}
                  onChange={handleChange}
                >
                  <div
                    style={{
                      width: "100px",
                      height: "100px",
                      borderRadius: "50%",
                      overflow: "hidden",
                      position: "relative",
                    }}
                  >
                    {imageUrl && (
                      <Image
                        src={imageUrl}
                        alt="avatar"
                        fill
                        style={{
                          objectFit: "cover",
                        }}
                      />
                    )}
                  </div>
                </Upload>
              </div>
            </Flex>
            <Divider />
            <ProDescriptions column={1}>
              <ProDescriptions.Item
                label={
                  <>
                    <UserOutlined />
                    Username
                  </>
                }
              >
                {user.userName}
              </ProDescriptions.Item>
              <ProDescriptions.Item
                label={
                  <>
                    <PhoneOutlined />
                    Phone
                  </>
                }
              >
                {user.phonenumber}
              </ProDescriptions.Item>
              <ProDescriptions.Item
                label={
                  <>
                    <MailOutlined />
                    Email
                  </>
                }
              >
                {user.email}
              </ProDescriptions.Item>
              <ProDescriptions.Item
                label={
                  <>
                    <FontAwesomeIcon icon={faSitemap} />
                    Department
                  </>
                }
              >
                {user.deptName}/{user.postGroup}
              </ProDescriptions.Item>
              <ProDescriptions.Item
                label={
                  <>
                    <FontAwesomeIcon icon={faUsers} />
                    Role
                  </>
                }
              >
                {user.roleName}
              </ProDescriptions.Item>
              <ProDescriptions.Item
                label={
                  <>
                    <CalendarOutlined />
                    Created
                  </>
                }
              >
                {user.createTime}
              </ProDescriptions.Item>
            </ProDescriptions>
          </ProCard>
          <ProCard colSpan={{ xs: 24, sm: 14, md: 16 }} title="Basic Info" headerBordered bordered hoverable>
            <Tabs defaultActiveKey="1" items={items} />
          </ProCard>
        </ProCard>
      )}
    </PageContainer>
  );
}
