"use client";

import {
  PageContainer,
  ProDescriptions,
  ProTable,
  ProCard,
  ProForm,
  ProFormText,
  ProSkeleton,
} from "@ant-design/pro-components";

import type { ProColumns } from "@ant-design/pro-components";

import { Divider, message, Flex, Button } from "antd";

import { fetchApi } from "@/app/_modules/func";

import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";

export default function UserAuth({ params }: { params: { userid: string } }) {
  const { push } = useRouter();

  //User info
  const [user, setUser] = useState<any>({});
  //Role info
  const [roles, setRoles] = useState([]);

  const getUserData = async () => {
    const body = await fetchApi(
      `/api/system/user/authRole/${params.userid}`,
      push
    );
    if (body !== undefined) {
      if (body.code == 200) {
        setUser(body.user);
        setRoles(body.roles);

        setSelectedRowKeys(body.user.roles.map((item: any) => item.roleId));
      }
    }
  };

  useEffect(() => {
    getUserData();
  }, []);

  //Table column definitions
  const columns: ProColumns[] = [
    {
      title: "Index",
      dataIndex: "index",
      valueType: "indexBorder",
      width: 48,
    },
    {
      title: "Role ID",
      dataIndex: "roleId",
      search: false,
    },
    {
      title: "Role Name",
      dataIndex: "roleName",
      search: false,
    },
    {
      title: "Permission Key",
      dataIndex: "roleKey",
      search: false,
    },
    {
      title: "Created",
      dataIndex: "createTime",
    },
  ];

  //Selected row operations
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);

  const rowSelection = {
    onChange: (newSelectedRowKeys: React.Key[]) => {
      setSelectedRowKeys(newSelectedRowKeys);
    },
  };

  //Current page size
  const defaultPageSize = 10;

  //Submit button loading state
  const [confirmLoding, setConfirmLoading] = useState(false);

  //Update user roles
  const updateAuth = async () => {
    setConfirmLoading(true);
    const queryParam = {
      userId: user.userId,
      roleIds: selectedRowKeys.join(","),
    };

    const body = await fetchApi(
      `/api/system/user/authRole?${new URLSearchParams(queryParam)}`,
      push,
      {
        method: "PUT",
      }
    );

    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Authorization successful");
      } else {
        message.error(body.msg);
      }
    }

    setConfirmLoading(false);
  };

  return (
    <PageContainer
      header={{
        title: "Assign Roles",
        onBack(e) {
          push("/system/user");
        },
      }}
    >
      {Object.keys(user).length === 0 ? (
        <ProSkeleton type="list" />
      ) : (
        <>
          <ProCard title="Basic Info">
            <ProDescriptions column={{ xs: 1, sm: 2 }}>
              <ProDescriptions.Item label="User Nickname">
                {user.nickName}
              </ProDescriptions.Item>
              <ProDescriptions.Item label="Username">
                {user.userName}
              </ProDescriptions.Item>
            </ProDescriptions>
          </ProCard>
          <Divider />
          <ProCard title="Role Info">
            <ProTable
              rowKey="roleId"
              scroll={{ x: "max-content" }}
              rowSelection={{
                selectedRowKeys,
                ...rowSelection,
              }}
              tableAlertRender={false}
              columns={columns}
              dataSource={roles}
              pagination={{
                defaultPageSize: defaultPageSize,
                showQuickJumper: true,
                showSizeChanger: true,
                // onChange: pageChange,
              }}
              search={false}
              dateFormatter="string"
              toolbar={{
                actions: [],
                settings: [],
              }}
            />
          </ProCard>
          <ProCard>
            <Flex justify="center" gap="middle">
              <Button href="/system/user">Back</Button>
              <Button
                type="primary"
                onClick={updateAuth}
                loading={confirmLoding}
              >
                Submit
              </Button>
            </Flex>
          </ProCard>
        </>
      )}
    </PageContainer>
  );
}
