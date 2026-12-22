"use client";

import { fetchApi, fetchFile } from "@/app/_modules/func";
import { useResponsive } from "@/app/_modules/useResponsive";
import {
  CaretDownOutlined,
  CheckOutlined,
  CloseOutlined,
  DeleteOutlined,
  ExclamationCircleFilled,
  FileAddOutlined,
  KeyOutlined,
  LoadingOutlined,
  PlusOutlined,
  ReloadOutlined,
  SearchOutlined,
} from "@ant-design/icons";
import type {
  ActionType,
  ProColumns,
  ProFormInstance,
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
import type { GetProp, TreeDataNode, UploadProps } from "antd";
import {
  Button,
  Checkbox,
  Col,
  Dropdown,
  Flex,
  Form,
  Input,
  message,
  Modal,
  Row,
  Space,
  Spin,
  Switch,
  Tree,
  Typography,
  Upload,
} from "antd";
import { useRouter } from "next/navigation";

import {
  faDownload,
  faPenToSquare,
  faToggleOff,
  faToggleOn,
  faUpload,
  faUsers,
} from "@fortawesome/free-solid-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";

import { useEffect, useMemo, useRef, useState } from "react";

type FileType = Parameters<GetProp<UploadProps, "beforeUpload">>[0];

const { Dragger } = Upload;

export type OptionType = {
  label: string;
  value: string | number;
};

export default function User() {
  const { push } = useRouter();
  const { isMobile } = useResponsive();

  // Default password for new user
  const [defaultPassword, setDefaultPassword] = useState("");

  useEffect(() => {
    queryDefaultPassword();
    queryPostion();
    queryOrgTree();
  }, []);

  // Control row status value recovery
  const [rowStatusMap, setRowStatusMap] = useState<{ [key: number]: boolean }>(
    {}
  );

  // Table column definitions
  const columns: ProColumns[] = [
    {
      title: "User ID",
      dataIndex: "userId",
      search: false,
    },
    {
      title: "Username",
      fieldProps: {
        placeholder: "Enter username",
      },
      dataIndex: "userName",
      ellipsis: true,
      sorter: true,
      order: 4,
    },
    {
      title: "Nickname",
      dataIndex: "nickName",
      ellipsis: true,
      sorter: true,
      search: false,
    },
    {
      title: "Department",
      key: "deptName",
      search: false,
      render: (text, record) => record.dept?.deptName,
    },

    {
      title: "Phone",
      fieldProps: {
        placeholder: "Enter phone number",
      },
      dataIndex: "phonenumber",
      order: 3,
    },
    {
      title: "Status",
      fieldProps: {
        placeholder: "Select user status",
      },
      dataIndex: "status",
      valueType: "select",
      order: 2,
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
            <Switch
              checkedChildren={<CheckOutlined />}
              unCheckedChildren={<CloseOutlined />}
              defaultChecked={record.status === "0"}
              checked={rowStatusMap[record.userId]}
              disabled={record.userId == 1}
              onChange={(checked, event) => {
                showSwitchUserStatusModal(checked, record);
              }}
            />
          </Space>
        );
      },
    },
    {
      title: "Created",
      dataIndex: "createTime",
      valueType: "dateTime",
      search: false,
      sorter: true,
    },
    {
      title: "Created",
      fieldProps: {
        placeholder: ["Start Date", "End Date"],
      },
      dataIndex: "createTimeRange",
      valueType: "dateRange",
      hideInTable: true,
      order: 1,
      search: {
        transform: (value) => {
          return {
            "params[beginTime]": `${value[0]} 00:00:00`,
            "params[endTime]": `${value[1]} 23:59:59`,
          };
        },
      },
    },
    {
      title: "Actions",
      key: "option",
      search: false,
      render: (_, record) => {
        if (record.userId != 1) {
          // Mobile: show all actions in a single dropdown menu
          if (isMobile) {
            return [
              <Dropdown
                key="mobileActionsDropdown"
                menu={{
                  items: [
                    {
                      key: "edit",
                      label: "Edit",
                      icon: <FontAwesomeIcon icon={faPenToSquare} />,
                      onClick: () => showRowModifyModal(record),
                    },
                    {
                      key: "delete",
                      label: "Delete",
                      icon: <DeleteOutlined />,
                      danger: true,
                      onClick: () => onClickDeleteRow(record),
                    },
                    {
                      type: "divider" as const,
                    },
                    {
                      key: "resetPwd",
                      label: "Reset Password",
                      icon: <KeyOutlined />,
                      onClick: () => modifyUserPwd(record),
                    },
                    {
                      key: "assignRoles",
                      label: "Assign Roles",
                      icon: <FontAwesomeIcon icon={faUsers} />,
                      onClick: () => push(`/system/user/auth/${record.userId}`),
                    },
                  ],
                }}
              >
                <Button type="link" icon={<CaretDownOutlined />}>
                  Actions
                </Button>
              </Dropdown>,
            ];
          }
          // Desktop: show Edit/Delete buttons + More dropdown
          return [
            <Button
              key="modifyBtn"
              type="link"
              icon={<FontAwesomeIcon icon={faPenToSquare} />}
              onClick={() => showRowModifyModal(record)}
            >
              Edit
            </Button>,
            <Button
              key="deleteBtn"
              type="link"
              danger
              icon={<DeleteOutlined />}
              onClick={() => onClickDeleteRow(record)}
            >
              Delete
            </Button>,
            <Dropdown
              key="moreDrop"
              menu={{
                items: [
                  {
                    key: "1",
                    label: (
                      <a
                        onClick={() => {
                          modifyUserPwd(record);
                        }}
                      >
                        Reset Password
                      </a>
                    ),
                    icon: <KeyOutlined />,
                  },
                  {
                    key: "2",
                    label: (
                      <a
                        onClick={() =>
                          push(`/system/user/auth/${record.userId}`)
                        }
                      >
                        Assign Roles
                      </a>
                    ),
                    icon: <FontAwesomeIcon icon={faUsers} />,
                  },
                ],
              }}
            >
              <a onClick={(e) => e.preventDefault()}>
                <Space>
                  More
                  <CaretDownOutlined />
                </Space>
              </a>
            </Dropdown>,
          ];
        }
      },
    },
  ];

  //Whether to show modify user dialog
  const [showModifyUserModal, setShowModifyUserModal] = useState(false);

  //Show modify user dialog
  const showRowModifyModal = (record?: any) => {
    queryUserInfo(record);
    setShowModifyUserModal(true);
  };

  //Whether to show modify password
  const [showModifyUserPwdModal, setShowModifyUserPwdModal] = useState(false);

  //Reset password form reference
  const [pwdFormRef] = Form.useForm();

  const modifyUserPwd = (record: any) => {
    attachUserdata["userId"] = record.userId;
    attachUserdata["userName"] = record.userName;
    setAttachUserdata(attachUserdata);

    setShowModifyUserPwdModal(true);
  };

  //Confirm reset password
  const confirmModifyUserPwd = () => {
    pwdFormRef.submit();
  };

  //Cancel reset password
  const cancelModifyUserPwd = () => {
    setShowModifyUserPwdModal(false);
  };

  //Execute reset password
  const executeModifyUserPwd = async (values: any) => {
    setShowModifyUserPwdModal(false);
    values["userId"] = attachUserdata["userId"];
    const body = await fetchApi("/api/system/user/resetPwd", push, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(values),
    });
    if (body != undefined) {
      if (body.code == 200) {
        message.success(`Password changed successfully for ${attachUserdata["userName"]}`);
      } else {
        message.error(body.msg);
      }
    }
    pwdFormRef.resetFields();
  };

  //Query user data
  const getUser = async (params: any, sorter: any, filter: any) => {
    const searchParams = {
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

    //If organization id exists, add corresponding query parameter
    if (searchDeptId != 0) {
      queryParams.append("deptId", searchDeptId.toString());
    }

    const body = await fetchApi(`/api/system/user/list?${queryParams}`, push);

    if (body !== undefined) {
      body.rows.forEach((row: any) => {
        setRowStatusMap({ ...rowStatusMap, [row.userId]: row.status === "0" });
      });
    }

    return body;
  };

  //Show switch user status dialog
  const showSwitchUserStatusModal = (checked: boolean, record: any) => {
    setRowStatusMap({ ...rowStatusMap, [record.userId]: checked });

    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: `Are you sure you want to ${checked ? "enable" : "disable"} user "${record.userName}"?`,
      onOk() {
        executeSwitchStatus(checked, record.userId, () => {
          setRowStatusMap({ ...rowStatusMap, [record.userId]: !checked });
        });
      },
      onCancel() {
        setRowStatusMap({ ...rowStatusMap, [record.userId]: !checked });
      },
    });
  };

  //Confirm change user status
  const executeSwitchStatus = async (
    checked: boolean,
    userId: string,
    erroCallback: () => void
  ) => {
    const modifyData = {
      userId: userId,
      status: checked ? "0" : "1",
    };
    const body = await fetchApi(`/api/system/user/changeStatus`, push, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(modifyData),
    });

    if (body !== undefined) {
      if (body.code == 200) {
        message.success(body.msg);
      } else {
        message.error(body.msg);
        erroCallback();
      }
    }
  };

  //Delete button availability, only available when row selected
  const [rowCanDelete, setRowCanDelete] = useState(false);

  //Selected row operation
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [selectedRow, setSelectedRow] = useState(undefined as any);

  //Modify button availability
  const [rowCanModify, setRowCanModify] = useState(false);

  const rowSelection = {
    onChange: (newSelectedRowKeys: React.Key[], selectedRows: any[]) => {
      setSelectedRowKeys(newSelectedRowKeys);
      setRowCanDelete(newSelectedRowKeys && newSelectedRowKeys.length > 0);

      if (newSelectedRowKeys && newSelectedRowKeys.length == 1) {
        setSelectedRow(selectedRows[0]);
        setRowCanModify(true);
      } else {
        setRowCanModify(false);
        setSelectedRow(undefined);
      }
    },
    getCheckboxProps: (record: any) => ({
      disabled: record.userId == 1,
    }),
  };

  //Query organization id
  const [searchDeptId, setSearchDeptId] = useState(0);

  //Select organization tree to execute filter
  const selectOrgData = (selectedDeptKey: React.Key[]) => {
    if (selectedDeptKey && selectedDeptKey.length > 0) {
      setSearchDeptId(selectedDeptKey[0] as number);
    } else {
      setSearchDeptId(0);
    }

    if (formRef.current) {
      formRef.current.submit();
    }
  };

  //Organization selection data for search
  const [orgTreeData, setOrgTreeData] = useState([] as Array<TreeDataNode>);

  //Organization selection data for dialog
  const [orgSelectData, setOrgSelectData] = useState([]);

  //Query organization tree
  const queryOrgTree = async () => {
    const body = await fetchApi("/api/system/user/deptTree", push);
    if (body !== undefined) {
      setOrgTreeData(generateOrgTree(body.data));
      setSearchValue("");
      setOrgSelectData(body.data);
    }
  };

  //Search department value
  const [searchValue, setSearchValue] = useState("");

  //Search organization tree data
  const onSearchDept = (e: React.ChangeEvent<HTMLInputElement>) => {
    setSearchValue(e.target.value);
  };

  //Filtered organization tree display data after search
  const filterOrgTree = useMemo(() => {
    const loop = (data: TreeDataNode[]): TreeDataNode[] =>
      data.map((item) => {
        const strTitle = item.title as string;
        const index = strTitle.indexOf(searchValue);
        const beforeStr = strTitle.substring(0, index);
        const afterStr = strTitle.slice(index + searchValue.length);
        const title =
          index > -1 ? (
            <span>
              {beforeStr}
              <span style={{ color: "#f50" }}>{searchValue}</span>
              {afterStr}
            </span>
          ) : (
            <span>{strTitle}</span>
          );
        if (item.children) {
          return { title, key: item.key, children: loop(item.children) };
        }

        return {
          title,
          key: item.key,
        };
      });

    const data = loop(orgTreeData);
    return data;
  }, [orgTreeData, searchValue]);

  const generateOrgTree = (orgData: [] | undefined) => {
    if (!orgData) {
      return [];
    }
    const children: Array<TreeDataNode> = new Array<TreeDataNode>();

    orgData.forEach((parent: any) => {
      const hasChild = parent.children && parent.children.length > 0;
      const node: TreeDataNode = {
        title: parent.label,
        key: parent.id,
      };

      children.push(node);

      if (hasChild) {
        generateOrgChildTree(parent.children, node);
      }
    });
    return children;
  };

  const generateOrgChildTree = (orgData: [] | undefined, parent: TreeDataNode) => {
    if (!orgData) {
      return parent;
    }
    const children: Array<TreeDataNode> = new Array<TreeDataNode>();
    orgData.forEach((item: any) => {
      const hasChild = item.children && item.children.length > 0;
      const node: TreeDataNode = {
        title: item.label,
        key: item.id,
        isLeaf: !hasChild,
      };

      children.push(node);

      if (hasChild) {
        generateOrgChildTree(item.children, node);
      }
    });

    parent.children = children;
    return parent;
  };

  //Query gender type
  const querySexType = async () => {
    const body = await fetchApi(
      "/api/system/dict/data/type/sys_user_sex",
      push
    );
    if (body !== undefined) {
      return body.data;
    }
  };

  //Query new user preset password
  const queryDefaultPassword = async () => {
    const body = await fetchApi(
      "/api/system/config/configKey/sys.user.initPassword",
      push
    );
    if (body !== undefined) {
      setDefaultPassword(body.msg);
    }
  };

  //Post data
  const [positionValue, setPositionValue] = useState<{ [key: number]: string }>(
    {}
  );

  //Role data
  const [roleValue, setRoleValue] = useState<{ [key: number]: string }>({});

  //Query posts
  const queryPostion = async () => {
    const body = await fetchApi("/api/system/user/", push);

    if (body !== undefined) {
      body.posts.forEach((post: any) => {
        positionValue[post.postId] = post.postName;
        setPositionValue(positionValue);
      });
      body.roles.forEach((role: any) => {
        roleValue[role.roleId] = role.roleName;
        setRoleValue(roleValue);
      });
    }
  };

  //Confirm add user
  const executeAddUser = async (values: any) => {
    const body = await fetchApi("/api/system/user", push, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(values),
    });

    if (body != undefined) {
      if (body.code == 200) {
        message.success(body.msg);
        if (actionRef.current) {
          actionRef.current.reload();
        }
        return true;
      }

      message.error(body.msg);
      return false;
    }
    return false;
  };

  //Modify user form reference
  const modifyFormRef = useRef<ProFormInstance>();

  //Pending modify user post selectable data
  const [modifyPositionValue, setModifyPositionValue] = useState(
    [] as Array<OptionType>
  );
  //Pending modify user role selectable data
  const [modifyRoleValue, setModifyRoleValue] = useState(
    [] as Array<OptionType>
  );

  //User operation attached data
  const [attachUserdata, setAttachUserdata] = useState<{ [key: string]: any }>(
    {}
  );

  //Query user info
  const queryUserInfo = async (record?: any) => {
    const userId = record !== undefined ? record.userId : selectedRow.userId;
    const userName =
      record !== undefined ? record.userName : selectedRow.userName;

    attachUserdata["userId"] = userId;
    attachUserdata["userName"] = userName;

    setAttachUserdata(attachUserdata);

    if (userId !== undefined) {
      const body = await fetchApi(`/api/system/user/${userId}`, push);

      if (body !== undefined) {
        if (body.code == 200) {
          const positionArray: Array<OptionType> = new Array<OptionType>();
          body.posts.forEach((post: any) => {
            const option: OptionType = {
              label: post.postName,
              value: post.postId,
            };
            positionArray.push(option);
          });

          setModifyPositionValue(positionArray);

          const roeArray: Array<OptionType> = new Array<OptionType>();
          body.roles.forEach((role: any) => {
            const option: OptionType = {
              label: role.roleName,
              value: role.roleId,
            };
            roeArray.push(option);
          });

          setModifyRoleValue(roeArray);

          modifyFormRef?.current?.setFieldsValue({
            nickName: body.data.nickName,
            deptId: body.data.deptId,
            phonenumber: body.data.phonenumber,
            email: body.data.email,
            sex: body.data.sex,
            status: body.data.status,
            postIds: body.postIds,
            roleIds: body.roleIds,
            remark: body.data.remark,
          });
        }
      }
    }
  };

  //Confirm modify user
  const executeModifyUser = async (values: any) => {
    values["userId"] = attachUserdata["userId"];
    values["userName"] = attachUserdata["userName"];

    const body = await fetchApi("/api/system/user", push, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(values),
    });

    if (body !== undefined) {
      if (body.code == 200) {
        message.success(body.msg);
        //Refresh list
        if (actionRef.current) {
          actionRef.current.reload();
        }
        return true;
      }
      message.error(body.msg);
      return false;
    }
  };

  //Click delete button
  const onClickDeleteRow = (record?: any) => {
    const userId =
      record != undefined ? record.userId : selectedRowKeys.join(",");
    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: `Are you sure you want to delete user with ID "${userId}"?`,
      onOk() {
        executeDeleteRow(userId);
      },
      onCancel() {},
    });
  };

  //Selected upload file list
  const [fileList, setFileList] = useState<FileType[]>([]);

  //Before upload check
  const beforeUpload = (file: FileType) => {
    setFileList([file]);
    const isExcel =
      file.type ===
      "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    if (!isExcel) {
      message.error("Please upload xls or xlsx format files!");
      setFileList([]);
    }
    return false;
  };

  //Remove pending upload file
  const removeFile = () => {
    setFileList([]);
  };

  //Upload file whether to refresh existing user data
  const [uploadSupport, setUploadSupport] = useState(false);

  //File upload status
  const [uploading, setUploading] = useState(false);

  //Upload handling, will not execute in manual upload mode
  const handleChange: UploadProps["onChange"] = (info: any) => {
    if (info.file.status === "uploading") {
      setUploading(true);
      return;
    }
    if (info.file.status === "done") {
      setUploading(false);
      console.log(info.file.response);
      if (info.file.response.code == 200) {
        message.success(info.file.response.msg);
      } else {
        message.error(info.file.response.msg);
      }
    }
  };

  //Import dialog whether to show
  const [showImportModal, setShowImportModal] = useState(false);

  //Click import button
  const onClickImport = () => {
    setShowImportModal(true);
  };

  //Confirm delete selected user
  const executeDeleteRow = async (userId: any) => {
    const body = await fetchApi(`/api/system/user/${userId}`, push, {
      method: "DELETE",
    });
    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Deleted successfully");

        //Modify button back to not clickable
        setRowCanModify(false);
        //Delete button back to not clickable
        setRowCanDelete(false);
        //Selected row data reset to empty
        setSelectedRowKeys([]);
        //Refresh list
        if (actionRef.current) {
          actionRef.current.reload();
        }
      } else {
        message.error(body.msg);
      }
    }
  };

  //Confirm import
  const executeImport = async () => {
    if (fileList.length == 0) {
      message.error("Please select a file to upload");
      return;
    }

    setUploading(true);

    const file = fileList[0];
    const formData = new FormData();
    formData.append("file", file);
    const body = await fetchApi(
      `/api/system/user/importData?updateSupport=${uploadSupport}`,
      push,
      {
        method: "POST",
        body: formData,
      }
    );

    setUploading(false);
    setUploadSupport(false);

    if (body !== undefined) {
      setFileList([]);
      if (body.code == 200) {
        message.success("Users imported successfully");
        //Refresh list
        if (actionRef.current) {
          actionRef.current.reload();
        }
      } else {
        message.error(body.msg);
      }
    }
  };

  //Cancel import dialog
  const cancelImportModal = () => {
    setShowImportModal(false);
    setUploadSupport(false);
    setFileList([]);
  };

  //Search bar display status
  const [showSearch, setShowSearch] = useState(true);
  //Action object reference
  const actionRef = useRef<ActionType>();
  //Form object reference
  const formRef = useRef<ProFormInstance>();

  //Current page and page size
  const [page, setPage] = useState(1);
  const defaultPageSize = 10;
  const [pageSize, setPageSize] = useState(defaultPageSize);

  const pageChange = (page: number, pageSize: number) => {
    setPage(page);
    setPageSize(pageSize);
  };

  //Export users
  const exportTable = async () => {
    if (formRef.current) {
      const formData = new FormData();

      const data = {
        pageNum: page,
        pageSize: pageSize,
        ...formRef.current.getFieldsValue(),
      };

      Object.keys(data).forEach((key) => {
        if (data[key] !== undefined) {
          formData.append(key, data[key]);
        }
      });

      await fetchFile(
        "/api/system/user/export",
        push,
        {
          method: "POST",
          body: formData,
        },
        `user_${new Date().getTime()}.xlsx`
      );
    }
  };

  return (
    <PageContainer title={false}>
      <Row gutter={{ xs: 0, sm: 8, md: 8 }}>
        <Col xs={0} sm={6} md={6} className="hide-on-mobile">
          <ProCard>
            <Input
              style={{ marginBottom: 16 }}
              placeholder="Enter department name to search"
              prefix={<SearchOutlined />}
              onChange={onSearchDept}
            />
            {filterOrgTree.length > 0 ? (
              <Flex>
                <Tree
                  switcherIcon={<CaretDownOutlined />}
                  defaultExpandAll
                  onSelect={selectOrgData}
                  treeData={filterOrgTree}
                />
              </Flex>
            ) : (
              <Flex justify="center" style={{ marginTop: "16px" }}>
                <Spin />
              </Flex>
            )}
          </ProCard>
        </Col>
        <Col xs={24} sm={18} md={18}>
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
              // Form search items are passed from params to backend API
              const data = await getUser(params, sorter, filter);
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
              onChange: pageChange,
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
                <ModalForm
                  key="addmodal"
                  title="Add User"
                  trigger={
                    <Button icon={<PlusOutlined />} type="primary">
                      New
                    </Button>
                  }
                  autoFocusFirstInput
                  modalProps={{
                    destroyOnClose: true,
                  }}
                  submitTimeout={2000}
                  onFinish={executeAddUser}
                >
                  <ProForm.Group>
                    <ProFormText
                      width="md"
                      name="nickName"
                      label="Nickname"
                      placeholder="Enter nickname"
                      rules={[{ required: true, message: "Please enter nickname" }]}
                    />

                    <ProFormTreeSelect
                      width="md"
                      name="deptId"
                      label="Department"
                      placeholder="Select department"
                      request={async () => {
                        return orgSelectData;
                      }}
                      fieldProps={{
                        filterTreeNode: true,
                        showSearch: true,
                        treeNodeFilterProp: "label",
                        fieldNames: {
                          label: "label",
                          value: "id",
                        },
                      }}
                    />
                  </ProForm.Group>
                  <ProForm.Group>
                    <ProFormText
                      width="md"
                      name="phonenumber"
                      label="Phone"
                      placeholder="Enter phone number"
                      rules={[
                        {
                          pattern: /^1\d{10}$/,
                          message: "Please enter a valid phone number",
                        },
                      ]}
                    />
                    <ProFormText
                      width="md"
                      name="email"
                      label="Email"
                      placeholder="Enter email"
                      rules={[
                        { type: "email", message: "Please enter a valid email address" },
                      ]}
                    />
                  </ProForm.Group>
                  <ProForm.Group>
                    <ProFormText
                      width="md"
                      name="userName"
                      label="Username"
                      placeholder="Enter username"
                      rules={[{ required: true, message: "Please enter username" }]}
                    />
                    <ProFormText.Password
                      width="md"
                      name="password"
                      label="Password"
                      initialValue={defaultPassword}
                      placeholder="Enter password"
                    />
                  </ProForm.Group>
                  <ProForm.Group>
                    <ProFormSelect
                      width="md"
                      name="sex"
                      label="Gender"
                      request={querySexType}
                      fieldProps={{
                        fieldNames: {
                          label: "dictLabel",
                          value: "dictValue",
                        },
                      }}
                    />
                    <ProFormRadio.Group
                      name="status"
                      width="sm"
                      label="Status"
                      initialValue="0"
                      options={[
                        {
                          label: "Active",
                          value: "0",
                        },
                        {
                          label: "Disabled",
                          value: "1",
                        },
                      ]}
                    />
                  </ProForm.Group>
                  <ProForm.Group>
                    <ProFormSelect
                      width="md"
                      name="postIds"
                      label="Post"
                      fieldProps={{
                        mode: "multiple",
                      }}
                      valueEnum={positionValue}
                    />
                    <ProFormSelect
                      width="md"
                      name="roleIds"
                      label="Role"
                      fieldProps={{
                        mode: "multiple",
                      }}
                      valueEnum={roleValue}
                    />
                  </ProForm.Group>

                  <ProFormTextArea
                    name="remark"
                    label="Remark"
                    placeholder="Enter content"
                  />
                </ModalForm>,
                <ModalForm
                  key="modifymodal"
                  title="Edit User"
                  formRef={modifyFormRef}
                  trigger={
                    <Button
                      icon={<FontAwesomeIcon icon={faPenToSquare} />}
                      disabled={!rowCanModify}
                      onClick={() => showRowModifyModal()}
                    >
                      Edit
                    </Button>
                  }
                  open={showModifyUserModal}
                  autoFocusFirstInput
                  modalProps={{
                    destroyOnClose: true,
                    onCancel: () => {
                      setShowModifyUserModal(false);
                    },
                  }}
                  submitTimeout={2000}
                  onFinish={executeModifyUser}
                >
                  <ProForm.Group>
                    <ProFormText
                      width="md"
                      name="nickName"
                      label="Nickname"
                      placeholder="Enter nickname"
                      rules={[{ required: true, message: "Please enter nickname" }]}
                    />

                    <ProFormTreeSelect
                      width="md"
                      name="deptId"
                      label="Department"
                      placeholder="Select department"
                      request={async () => {
                        return orgSelectData;
                      }}
                      fieldProps={{
                        filterTreeNode: true,
                        showSearch: true,
                        treeNodeFilterProp: "label",
                        fieldNames: {
                          label: "label",
                          value: "id",
                        },
                      }}
                    />
                  </ProForm.Group>
                  <ProForm.Group>
                    <ProFormText
                      width="md"
                      name="phonenumber"
                      label="Phone"
                      placeholder="Enter phone number"
                      rules={[
                        {
                          pattern: /^1\d{10}$/,
                          message: "Please enter a valid phone number",
                        },
                      ]}
                    />
                    <ProFormText
                      width="md"
                      name="email"
                      label="Email"
                      placeholder="Enter email"
                      rules={[
                        { type: "email", message: "Please enter a valid email address" },
                      ]}
                    />
                  </ProForm.Group>
                  <ProForm.Group>
                    <ProFormSelect
                      width="md"
                      name="sex"
                      label="Gender"
                      request={querySexType}
                      fieldProps={{
                        fieldNames: {
                          label: "dictLabel",
                          value: "dictValue",
                        },
                      }}
                    />
                    <ProFormRadio.Group
                      name="status"
                      width="sm"
                      label="Status"
                      options={[
                        {
                          label: "Active",
                          value: "0",
                        },
                        {
                          label: "Disabled",
                          value: "1",
                        },
                      ]}
                    />
                  </ProForm.Group>
                  <ProForm.Group>
                    <ProFormSelect
                      width="md"
                      name="postIds"
                      label="Post"
                      fieldProps={{
                        mode: "multiple",
                      }}
                      options={modifyPositionValue}
                    />
                    <ProFormSelect
                      width="md"
                      name="roleIds"
                      label="Role"
                      fieldProps={{
                        mode: "multiple",
                      }}
                      options={modifyRoleValue}
                    />
                  </ProForm.Group>

                  <ProFormTextArea
                    name="remark"
                    label="Remark"
                    placeholder="Enter content"
                  />
                </ModalForm>,

                <Button
                  key="danger"
                  danger
                  icon={<DeleteOutlined />}
                  disabled={!rowCanDelete}
                  onClick={() => onClickDeleteRow()}
                >
                  Delete
                </Button>,
                <Button
                  key="import"
                  type="primary"
                  icon={<FontAwesomeIcon icon={faUpload} />}
                  onClick={onClickImport}
                >
                  Import
                </Button>,
                <Button
                  key="export"
                  type="primary"
                  icon={<FontAwesomeIcon icon={faDownload} />}
                  onClick={exportTable}
                >
                  Export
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
        </Col>
      </Row>

      <Modal
        title={`Change Password for ${attachUserdata["userName"]}`}
        open={showModifyUserPwdModal}
        onOk={confirmModifyUserPwd}
        onCancel={cancelModifyUserPwd}
      >
        <Form form={pwdFormRef} onFinish={executeModifyUserPwd}>
          <Form.Item
            label="New Password"
            name="password"
            rules={[{ required: true, message: "Please enter new password" }]}
          >
            <Input.Password />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="User Import"
        open={showImportModal}
        onOk={executeImport}
        onCancel={cancelImportModal}
      >
        <Flex justify="center">
          <div>
            <Dragger
              name="file"
              accept=".xls,.xlsx"
              listType="text"
              multiple={false}
              fileList={fileList}
              beforeUpload={beforeUpload}
              onChange={handleChange}
              onRemove={removeFile}
              showUploadList={{
                showDownloadIcon: false,
                showRemoveIcon: true,
                removeIcon: <CloseOutlined />,
              }}
            >
              <p className="ant-upload-drag-icon">
                {uploading ? <LoadingOutlined /> : <FileAddOutlined />}
              </p>
              <p className="ant-upload-text">Click here or drag and drop files to upload</p>
              <p className="ant-upload-hint">Only xls and xlsx format files are supported</p>
            </Dragger>
          </div>
        </Flex>
        <Flex justify="center" style={{ marginTop: 30 }}>
          <Typography.Text>
            <Checkbox
              checked={uploadSupport}
              onChange={(e) => {
                setUploadSupport(e.target.checked);
              }}
            >
              Allow updating existing user data
            </Checkbox>
          </Typography.Text>
        </Flex>
      </Modal>
    </PageContainer>
  );
}
