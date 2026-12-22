"use client";

import { fetchApi, fetchFile } from "@/app/_modules/func";
import {
  CaretDownOutlined,
  CheckOutlined,
  CloseOutlined,
  DeleteOutlined,
  ExclamationCircleFilled,
  EyeOutlined,
  PlusOutlined,
  ReloadOutlined,
  SearchOutlined,
  KeyOutlined,
  LoadingOutlined,
  CloudUploadOutlined,
  FileAddOutlined,
} from "@ant-design/icons";
import type {
  ProColumns,
  ProFormInstance,
  ActionType,
} from "@ant-design/pro-components";
import {
  ModalForm,
  PageContainer,
  ProCard,
  ProForm,
  ProFormRadio,
  ProFormSelect,
  ProFormText,
  ProFormTextArea,
  ProFormTreeSelect,
  ProTable,
} from "@ant-design/pro-components";

import type { TreeDataNode, MenuProps, UploadProps, GetProp } from "antd";
import {
  Button,
  Col,
  Flex,
  Input,
  message,
  Modal,
  Row,
  Space,
  Spin,
  Switch,
  Tree,
  Dropdown,
  Form,
  Upload,
  Typography,
  Checkbox,
  Tag,
} from "antd";
import { useRouter } from "next/navigation";

import {
  faDownload,
  faPenToSquare,
  faToggleOff,
  faToggleOn,
  faUpload,
  faUsers,
  faCheck,
  faXmark,
} from "@fortawesome/free-solid-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";

import { useEffect, useMemo, useRef, useState } from "react";

type FileType = Parameters<GetProp<UploadProps, "beforeUpload">>[0];

const { Dragger } = Upload;

export type OptionType = {
  label: string;
  value: string | number;
};

export default function RoleAuth({ params }: { params: { roleid: string } }) {
  const { push } = useRouter();

  const roleId = params.roleid;

  //Table column definitions
  const columns: ProColumns[] = [
    {
      title: "Username",
      dataIndex: "userName",
      order: 2,
    },
    {
      title: "Nickname",
      dataIndex: "nickName",
      search: false,
    },

    {
      title: "Email",
      dataIndex: "email",
      search: false,
    },
    {
      title: "Phone",
      dataIndex: "phonenumber",
      order: 1,
    },
    {
      title: "Status",
      dataIndex: "status",
      search: false,
      valueEnum: {
        0: {
          text: "Active",
          status: "0",
        },
        1: {
          text: "Disabled",
          status: "1",
        },
      },
      render: (text, record) => {
        return (
          <Space>
            <Tag
              color={record.status == 0 ? "green" : "red"}
              icon={
                record.status == 0 ? (
                  <FontAwesomeIcon icon={faCheck} />
                ) : (
                  <FontAwesomeIcon icon={faXmark} />
                )
              }
            >
              {text}
            </Tag>
          </Space>
        );
      },
    },
    {
      title: "Created",
      dataIndex: "createTime",
      valueType: "dateTime",
      search: false,
    },
    {
      title: "Actions",
      key: "option",
      search: false,
      render: (_, record) => {
        if (record.userId != 1)
          return [
            <Button
              key="deleteBtn"
              type="link"
              danger
              icon={<DeleteOutlined />}
              onClick={() => onClickRemoveAuth(record)}
            >
              Revoke Authorization
            </Button>,
          ];
      },
    },
  ];

  //Unassigned user column definitions
  const unAllocateColumns: ProColumns[] = [
    {
      title: "Username",
      dataIndex: "userName",
      order: 2,
    },
    {
      title: "Nickname",
      dataIndex: "nickName",
      search: false,
    },

    {
      title: "Email",
      dataIndex: "email",
      search: false,
    },
    {
      title: "Phone",
      dataIndex: "phonenumber",
      order: 1,
    },
    {
      title: "Status",
      dataIndex: "status",
      search: false,
      valueEnum: {
        0: {
          text: "Active",
          status: "0",
        },
        1: {
          text: "Disabled",
          status: "1",
        },
      },
      render: (text, record) => {
        return (
          <Space>
            <Tag
              color={record.status == 0 ? "green" : "red"}
              icon={
                record.status == 0 ? (
                  <FontAwesomeIcon icon={faCheck} />
                ) : (
                  <FontAwesomeIcon icon={faXmark} />
                )
              }
            >
              {text}
            </Tag>
          </Space>
        );
      },
    },
    {
      title: "Created",
      dataIndex: "createTime",
      valueType: "dateTime",
      search: false,
    },
  ];

  //Query role authorization data
  const getRoleAllocate = async (params: any, sorter: any, filter: any) => {
    const searchParams = {
      roleId: roleId,
      pageNum: params.current,
      ...params,
    };

    delete searchParams.current;

    const queryParams = new URLSearchParams(searchParams);

    Object.keys(sorter).forEach((key) => {
      queryParams.append("orderByColumn", key);
      if (sorter[key] === "ascend") {
        queryParams.append("isAsc", "ascending");
      } else {
        queryParams.append("isAsc", "descending");
      }
    });

    const body = await fetchApi(
      `/api/system/role/authUser/allocatedList?${queryParams}`,
      push
    );

    if (body !== undefined) {
      return body;
    }
  };

  //Query role unauthorized data
  const getRoleUnallocate = async (params: any, sorter: any, filter: any) => {
    const searchParams = {
      roleId: roleId,
      pageNum: params.current,
      ...params,
    };

    delete searchParams.current;

    const queryParams = new URLSearchParams(searchParams);

    Object.keys(sorter).forEach((key) => {
      queryParams.append("orderByColumn", key);
      if (sorter[key] === "ascend") {
        queryParams.append("isAsc", "ascending");
      } else {
        queryParams.append("isAsc", "descending");
      }
    });

    const body = await fetchApi(
      `/api/system/role/authUser/unallocatedList?${queryParams}`,
      push
    );

    if (body !== undefined) {
      return body;
    }
  };

  //Revoke authorization button enabled only when row selected
  const [rowCanRemoveAuth, setCanRemoveAuth] = useState(false);

  //Click batch revoke authorization button
  const onClickBatchRemoveAuth = () => {
    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: `Are you sure you want to revoke role authorization for selected users?`,
      onOk() {
        executeBatchRemoveRoleAuth();
      },
      onCancel() {},
    });
  };

  //Click revoke authorization button
  const onClickRemoveAuth = (record: any) => {
    const userId = record.userId;

    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: `Are you sure you want to revoke role authorization for user "${record.userName}"?`,
      onOk() {
        executeRemoveRoleAuth(userId);
      },
      onCancel() {},
    });
  };

  //Execute batch revoke user role authorization
  const executeBatchRemoveRoleAuth = async () => {
    const data = {
      roleId: roleId,
      userIds: selectedRowKeys.join(","),
    };

    const body = await fetchApi(
      `/api/system/role/authUser/cancelAll?${new URLSearchParams(data)}`,
      push,
      {
        method: "PUT",
      }
    );

    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Batch authorization revocation successful");
      } else {
        message.error(body.msg);
      }

      setSelectedRowKeys([]);
      //Refresh table
      if (actionRef.current) {
        actionRef.current.reload();
      }
    }
  };

  //Execute revoke user role authorization
  const executeRemoveRoleAuth = async (userId: any) => {
    const data = {
      roleId: roleId,
      userId: userId,
    };

    const body = await fetchApi("/api/system/role/authUser/cancel", push, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(data),
    });

    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Authorization revocation successful");
      } else {
        message.error(body.msg);
      }

      //Refresh table
      if (actionRef.current) {
        actionRef.current.reload();
      }
    }
  };

  //Selected row operations
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);

  const rowSelection = {
    onChange: (newSelectedRowKeys: React.Key[]) => {
      setSelectedRowKeys(newSelectedRowKeys);
      setCanRemoveAuth(newSelectedRowKeys && newSelectedRowKeys.length > 0);
    },
  };

  //Unauthorized user selected row operations
  const [selectedRowKeysUnallocate, setSelectedRowKeysUnallocate] = useState<
    React.Key[]
  >([]);

  const rowSelectionUnallocate = {
    onChange: (newSelectedRowKeys: React.Key[]) => {
      setSelectedRowKeysUnallocate(newSelectedRowKeys);
    },
  };

  //Whether to show assign user dialog
  const [showUnallocateModal, setShowUnallocateModal] = useState(false);

  //Show assign user dialog
  const onClickShowModal = () => {
    if (unallocateActionRef.current) {
      unallocateActionRef.current.reload();
    }

    setShowUnallocateModal(true);
  };

  //Confirm assign new user
  const confirmAddUnallocate = async () => {
    const data = {
      roleId: roleId,
      userIds: selectedRowKeysUnallocate.join(","),
    };

    const body = await fetchApi(
      `/api/system/role/authUser/selectAll?${new URLSearchParams(data)}`,
      push,
      {
        method: "PUT",
      }
    );

    if (body !== undefined) {
      if (body.code == 200) {
        message.success(body.msg);
      } else {
        message.error(body.msg);
      }
    }

    setSelectedRowKeysUnallocate([]);

    if (unallocateActionRef.current) {
      unallocateActionRef.current.reload();
    }

    console.log(selectedRowKeysUnallocate);

    if (actionRef.current) {
      actionRef.current.reload();
    }

    setShowUnallocateModal(false);
  };

  //Cancel assign user
  const cancelAddUnallocate = () => {
    setShowUnallocateModal(false);
  };

  //Search bar display state
  const [showSearch, setShowSearch] = useState(true);
  //Action object reference
  const actionRef = useRef<ActionType>();
  //Form object reference
  const formRef = useRef<ProFormInstance>();

  //Unassigned user list action object reference
  const unallocateActionRef = useRef<ActionType>();

  //Current default page size
  const defaultPageSize = 10;

  return (
    <PageContainer
      header={{
        title: "Assign Users",
        onBack(e) {
          push("/system/role");
        },
      }}
    >
      <ProTable
        formRef={formRef}
        rowKey="userId"
        scroll={{ x: "max-content" }}
        rowSelection={{
          selectedRowKeys,
          ...rowSelection,
        }}
        columns={columns}
        request={async (params: any, sorter: any, filter: any) => {
          // Form search items are passed from params to backend API.
          const data = await getRoleAllocate(params, sorter, filter);
          if (data !== undefined) {
            return Promise.resolve({
              data: data.rows,
              success: true,
              total: data.total,
            });
          }
          return Promise.resolve({
            data: [],
            success: true,
          });
        }}
        pagination={{
          defaultPageSize: defaultPageSize,
          showQuickJumper: true,
          showSizeChanger: true,
        }}
        search={
          showSearch
            ? {
                defaultCollapsed: false,
                searchText: "Search",
              }
            : false
        }
        dateFormatter="string"
        actionRef={actionRef}
        toolbar={{
          actions: [
            <Button icon={<PlusOutlined />} key="allocate" type="primary" onClick={onClickShowModal}>
              Add User
            </Button>,

            <Button
              key="unallocate"
              danger
              icon={<DeleteOutlined />}
              disabled={!rowCanRemoveAuth}
              onClick={() => onClickBatchRemoveAuth()}
            >
              Batch Revoke Authorization
            </Button>,
          ],
          settings: [
            {
              key: "switch",
              icon: showSearch ? (
                <FontAwesomeIcon icon={faToggleOn} />
              ) : (
                <FontAwesomeIcon icon={faToggleOff} />
              ),
              tooltip: showSearch ? "Hide Search Bar" : "Show Search Bar",
              onClick: (key: string | undefined) => {
                setShowSearch(!showSearch);
              },
            },
            {
              key: "refresh",
              tooltip: "Refresh",
              icon: <ReloadOutlined />,
              onClick: (key: string | undefined) => {
                if (actionRef.current) {
                  actionRef.current.reload();
                }
              },
            },
          ],
        }}
      />
      <Modal
        title={`Select User`}
        width={1000}
        open={showUnallocateModal}
        onOk={confirmAddUnallocate}
        onCancel={cancelAddUnallocate}
      >
        <ProTable
          rowKey="userId"
          scroll={{ x: "max-content" }}
          rowSelection={{
            selectedRowKeys: selectedRowKeysUnallocate,
            ...rowSelectionUnallocate,
          }}
          columns={unAllocateColumns}
          request={async (params: any, sorter: any, filter: any) => {
            // Form search items are passed from params to backend API.
            const data = await getRoleUnallocate(params, sorter, filter);
            if (data !== undefined) {
              return Promise.resolve({
                data: data.rows,
                success: true,
                total: data.total,
              });
            }
            return Promise.resolve({
              data: [],
              success: true,
            });
          }}
          pagination={{
            defaultPageSize: defaultPageSize,
            showQuickJumper: true,
            showSizeChanger: true,
          }}
          search={
            showSearch
              ? {
                  defaultCollapsed: false,
                  searchText: "Search",
                }
              : false
          }
          dateFormatter="string"
          actionRef={unallocateActionRef}
          toolbar={{
            actions: [],
            settings: [],
          }}
        />
      </Modal>
    </PageContainer>
  );
}
