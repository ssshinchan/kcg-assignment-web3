"use client";

import { fetchApi } from "@/app/_modules/func";
import { useResponsive } from "@/app/_modules/useResponsive";
import {
  CaretDownOutlined,
  DeleteOutlined,
  ExclamationCircleFilled,
  PlusOutlined,
  ReloadOutlined,
} from "@ant-design/icons";
import type {
  ActionType,
  ProColumns,
  ProFormInstance,
} from "@ant-design/pro-components";
import {
  ModalForm,
  PageContainer,
  ProForm,
  ProFormDigit,
  ProFormRadio,
  ProFormText,
  ProFormTreeSelect,
  ProTable,
} from "@ant-design/pro-components";
import { Button, Dropdown, message, Modal, Space, Tag } from "antd";
import { useRouter } from "next/navigation";

import {
  faArrowsUpDown,
  faCheck,
  faPenToSquare,
  faToggleOff,
  faToggleOn,
  faXmark,
} from "@fortawesome/free-solid-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";

import { useRef, useState } from "react";

//Query table data API
const queryAPI = "/api/system/dept/list";
//Create data API
const newAPI = "/api/system/dept";
//Modify data API
const modifyAPI = "/api/system/dept";
//Query detail data API
const queryDetailAPI = "/api/system/dept";
//Delete API
const deleteAPI = "/api/system/dept";

export default function Dept() {
  const { push } = useRouter();
  const isMobile = useResponsive().isMobile;

  //Table column definitions
  const columns: ProColumns[] = [
    {
      title: "Department Name",
      fieldProps: {
        placeholder: "Enter department name",
      },
      dataIndex: "deptName",
      order: 2,
    },
    {
      title: "Order",
      dataIndex: "orderNum",
      search: false,
    },
    {
      title: "Status",
      fieldProps: {
        placeholder: "Select department status",
      },
      dataIndex: "status",
      valueType: "select",
      render: (_, record) => {
        return (
          <Space>
            <Tag
              color={record.status === "0" ? "green" : "red"}
              icon={
                record.status == 0 ? (
                  <FontAwesomeIcon icon={faCheck} />
                ) : (
                  <FontAwesomeIcon icon={faXmark} />
                )
              }
            >
              {_}
            </Tag>
          </Space>
        );
      },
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
      order: 1,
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
        // Mobile: show all actions in a single dropdown menu
        if (isMobile) {
          const items: any[] = [
            {
              key: "edit",
              label: "Edit",
              icon: <FontAwesomeIcon icon={faPenToSquare} />,
              onClick: () => onClickShowRowModifyModal(record),
            },
            {
              key: "new",
              label: "New",
              icon: <PlusOutlined />,
              onClick: () => onClickAdd(record),
            },
          ];
          if (record.deptId != 100) {
            items.push({
              key: "delete",
              label: "Delete",
              icon: <DeleteOutlined />,
              danger: true,
              onClick: () => onClickDeleteRow(record),
            });
          }
          return [
            <Dropdown
              key="mobileActionsDropdown"
              menu={{ items }}
            >
              <Button type="link" icon={<CaretDownOutlined />}>
                Actions
              </Button>
            </Dropdown>,
          ];
        }
        // Desktop: show Edit/New/Delete buttons
        if (record.deptId == 100) {
          return [
            <Button
              key="modifyBtn"
              type="link"
              icon={<FontAwesomeIcon icon={faPenToSquare} />}
              onClick={() => onClickShowRowModifyModal(record)}
            >
              Edit
            </Button>,
            <Button
              key="newBtn"
              type="link"
              icon={<PlusOutlined />}
              onClick={() => onClickAdd(record)}
            >
              New
            </Button>,
          ];
        } else {
          return [
            <Button
              key="modifyBtn"
              type="link"
              icon={<FontAwesomeIcon icon={faPenToSquare} />}
              onClick={() => onClickShowRowModifyModal(record)}
            >
              Edit
            </Button>,
            <Button
              key="newBtn"
              type="link"
              icon={<PlusOutlined />}
              onClick={() => onClickAdd(record)}
            >
              New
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
          ];
        }
      },
    },
  ];

  //0.Query table data

  //All expandable row IDs
  const [defaultExpandKeys, setDefaultExpandKeys] = useState<any[]>([]);

  //Row expand control data
  const [expandKeys, setExpandKeys] = useState<any[]>([]);

  const queryTableData = async (params: any, sorter: any, filter: any) => {
    const searchParams = {
      ...params,
    };

    const queryParams = new URLSearchParams(searchParams);

    Object.keys(sorter).forEach((key) => {
      queryParams.append("orderByColumn", key);
      if (sorter[key] === "ascend") {
        queryParams.append("isAsc", "ascending");
      } else {
        queryParams.append("isAsc", "descending");
      }
    });

    const body = await fetchApi(`${queryAPI}?${queryParams}`, push);

    const root = getRoot(body.data);
    if (!root) {
      return body.data;
    }
    getChildren(body.data, root);
    const dataArray = [root];

    const newExpandedKeys: any[] = [];
    const render = (treeDatas: any[]) => {
      //Get all expandable parent nodes
      treeDatas.map((item) => {
        if (item.children) {
          newExpandedKeys.push(item.deptId);
          render(item.children);
        }
      });
      return newExpandedKeys;
    };

    const keys = render(dataArray);
    setDefaultExpandKeys(keys);
    setExpandKeys(keys);
    return dataArray;
  };

  const getRoot = (data: any[]) => {
    for (let index = 0; index < data.length; index++) {
      const item = data[index];
      if (item.parentId === 0) {
        return item;
      }
    }
  };

  const getChildren = (data: any[], parentNode: any) => {
    for (let index = 0; index < data.length; index++) {
      const item = data[index];
      if (item.parentId === parentNode.deptId) {
        parentNode.children.push(item);
        getChildren(data, item);
      }
    }

    if (parentNode.children.length == 0) {
      delete parentNode.children;
    }
  };

  //1.Create

  const [showAddModal, setShowAddModal] = useState(false);

  //Whether the new form has a parent node ID
  const [rowParentId, setRowParentId] = useState(100);

  //Click new, if clicked from row, set parent organization
  const onClickAdd = (record?: any) => {
    setRowParentId(record.deptId);
    setShowAddModal(true);
  };

  const cancelAddModal = () => {
    setShowAddModal(false);
    setRowParentId(100);
  };

  //Confirm create data
  const executeAddData = async (values: any) => {
    const body = await fetchApi(newAPI, push, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(values),
    });

    if (body != undefined) {
      if (body.code == 200) {
        message.success(body.msg);
        if (actionTableRef.current) {
          actionTableRef.current.reload();
        }
        setShowAddModal(false);
        return true;
      }

      message.error(body.msg);
      return false;
    }
    return false;
  };

  //2.Modify

  //Whether to show modify dialog
  const [isShowModifyDataModal, setIsShowModifyDataModal] = useState(false);

  //Show modify dialog
  const onClickShowRowModifyModal = (record: any) => {
    queryRowData(record);
    setIsShowModifyDataModal(true);
  };

  //Modify data form reference
  const modifyFormRef = useRef<ProFormInstance>();

  //Additional data for current operation
  const [operatRowData, setOperateRowData] = useState<{
    [key: string]: any;
  }>({});

  //Query and load detail info for modification
  const queryRowData = async (record: any) => {
    const deptId = record.deptId;

    operatRowData["deptId"] = deptId;
    operatRowData["ancestors"] = record.ancestors;

    setOperateRowData(operatRowData);

    if (deptId !== undefined) {
      const body = await fetchApi(`${queryDetailAPI}/${deptId}`, push);

      if (body !== undefined) {
        if (body.code == 200) {
          console.log("modi:", modifyFormRef);
          modifyFormRef?.current?.setFieldsValue({
            //Data to load into modify form
            parentId: body.data.parentId,
            deptName: body.data.deptName,
            orderNum: body.data.orderNum,
            leader: body.data.leader,
            phone: body.data.phone,
            email: body.data.email,
            status: body.data.status,
          });
        }
      }
    }
  };

  //Confirm modify data
  const executeModifyData = async (values: any) => {
    values["deptId"] = operatRowData["deptId"];
    values["ancestors"] = operatRowData["ancestors"];

    const body = await fetchApi(modifyAPI, push, {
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
        if (actionTableRef.current) {
          actionTableRef.current.reload();
        }
        setIsShowModifyDataModal(false);
        return true;
      }
      message.error(body.msg);
      return false;
    }
  };

  //3.Expand/Collapse

  //Click expand/collapse button
  const onClickExpandRow = () => {
    if (expandKeys.length > 0) {
      setExpandKeys([]);
    } else {
      setExpandKeys(defaultExpandKeys);
    }
  };

  //Handle row expand/collapse logic
  const handleExpand = (expanded: boolean, record: any) => {
    let keys = [...expandKeys];

    if (expanded) {
      keys.push(record.deptId);
    } else {
      keys = keys.filter((key: number) => key !== record.deptId);
    }

    setExpandKeys(keys);
  };

  //4.Export

  //5.Row selection

  //Search bar display state
  const [showSearch, setShowSearch] = useState(true);
  //Action object reference
  const actionTableRef = useRef<ActionType>();
  //Search form object reference
  const searchTableFormRef = useRef<ProFormInstance>();

  const getDeptList = async () => {
    const body = await fetchApi(queryAPI, push);
    if (body !== undefined) {
      const root = getRoot(body.data);
      if (!root) {
        return body.data;
      }
      getChildren(body.data, root);
      return [root];
    }
  };

  //Click delete button
  const onClickDeleteRow = (record: any) => {
    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: `Are you sure you want to delete department "${record.deptName}"?`,
      onOk() {
        executeDeleteRow(record.deptId);
      },
      onCancel() {},
    });
  };

  //Confirm delete selected department
  const executeDeleteRow = async (roleId: any) => {
    const body = await fetchApi(`${deleteAPI}/${roleId}`, push, {
      method: "DELETE",
    });
    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Deleted successfully");
        //Refresh list
        if (actionTableRef.current) {
          actionTableRef.current.reload();
        }
      } else {
        message.error(body.msg);
      }
    }
  };

  return (
    <PageContainer title={false}>
      <ProTable
        formRef={searchTableFormRef}
        rowKey="deptId"
        scroll={{ x: "max-content" }}
        columns={columns}
        expandable={{
          expandedRowKeys: expandKeys,
          onExpand: handleExpand,
        }}
        request={async (params: any, sorter: any, filter: any) => {
          // Form search items are passed from params to backend API.
          const data = await queryTableData(params, sorter, filter);
          if (data !== undefined) {
            return Promise.resolve({
              data: data,
              success: true,
              total: data.length,
            });
          }
          return Promise.resolve({
            data: [],
            success: true,
          });
        }}
        pagination={false}
        search={
          showSearch
            ? {
                defaultCollapsed: false,
                searchText: "Search",
              }
            : false
        }
        dateFormatter="string"
        actionRef={actionTableRef}
        toolbar={{
          actions: [
            <ModalForm
              key="addmodal"
              title="Add Department"
              open={showAddModal}
              trigger={
                <Button icon={<PlusOutlined />} type="primary">
                  New
                </Button>
              }
              autoFocusFirstInput
              modalProps={{
                destroyOnClose: true,
                onCancel: () => {
                  cancelAddModal();
                },
              }}
              submitTimeout={2000}
              onFinish={executeAddData}
            >
              <ProForm.Group>
                <ProFormTreeSelect
                  width="md"
                  name="parentId"
                  initialValue={rowParentId}
                  label="Parent Department"
                  placeholder="Select parent department"
                  rules={[{ required: true, message: "Please select parent department" }]}
                  request={getDeptList}
                  fieldProps={{
                    filterTreeNode: true,
                    showSearch: true,
                    treeNodeFilterProp: "label",
                    fieldNames: {
                      label: "deptName",
                      value: "deptId",
                    },
                  }}
                />
                <ProFormText
                  width="md"
                  name="deptName"
                  label="Department Name"
                  placeholder="Enter department name"
                  rules={[{ required: true, message: "Please enter department name" }]}
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormDigit
                  fieldProps={{ precision: 0 }}
                  width="md"
                  name="orderNum"
                  initialValue="0"
                  label="Order"
                  placeholder="Enter order"
                  rules={[{ required: true, message: "Please enter order" }]}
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
                <ProFormText
                  width="md"
                  name="leader"
                  label="Leader"
                  placeholder="Enter leader"
                />
                <ProFormText
                  width="md"
                  name="phone"
                  label="Phone"
                  placeholder="Enter phone"
                  rules={[
                    {
                      pattern: /^1\d{10}$/,
                      message: "Please enter a valid phone number",
                    },
                  ]}
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormText
                  width="md"
                  name="email"
                  label="Email"
                  placeholder="Enter email"
                  rules={[{ type: "email", message: "Please enter a valid email address" }]}
                />
              </ProForm.Group>
            </ModalForm>,
            <Button
              key="expand"
              icon={<FontAwesomeIcon icon={faArrowsUpDown} />}
              onClick={() => onClickExpandRow()}
            >
              Collapse/Expand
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
                if (actionTableRef.current) {
                  actionTableRef.current.reload();
                }
              },
            },
          ],
        }}
      />
      <ModalForm
        key="modifymodal"
        title="Edit Department"
        formRef={modifyFormRef}
        open={isShowModifyDataModal}
        autoFocusFirstInput
        modalProps={{
          destroyOnClose: true,
          onCancel: () => {
            setIsShowModifyDataModal(false);
          },
        }}
        submitTimeout={2000}
        onFinish={executeModifyData}
      >
        <ProForm.Group>
          <ProFormTreeSelect
            width="md"
            name="parentId"
            label="Parent Department"
            placeholder="Select parent department"
            rules={[{ required: true, message: "Please select parent department" }]}
            request={getDeptList}
            fieldProps={{
              filterTreeNode: true,
              showSearch: true,
              treeNodeFilterProp: "label",
              fieldNames: {
                label: "deptName",
                value: "deptId",
              },
            }}
          />
          <ProFormText
            width="md"
            name="deptName"
            label="Department Name"
            placeholder="Enter department name"
            rules={[{ required: true, message: "Please enter department name" }]}
          />
        </ProForm.Group>
        <ProForm.Group>
          <ProFormDigit
            fieldProps={{ precision: 0 }}
            width="md"
            name="orderNum"
            initialValue="0"
            label="Order"
            placeholder="Enter order"
            rules={[{ required: true, message: "Please enter order" }]}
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
          <ProFormText
            width="md"
            name="leader"
            label="Leader"
            placeholder="Enter leader"
          />
          <ProFormText
            width="md"
            name="phone"
            label="Phone"
            placeholder="Enter phone"
            rules={[
              {
                pattern: /^1\d{10}$/,
                message: "Please enter a valid phone number",
              },
            ]}
          />
        </ProForm.Group>
        <ProForm.Group>
          <ProFormText
            width="md"
            name="email"
            label="Email"
            placeholder="Enter email"
            rules={[{ type: "email", message: "Please enter a valid email address" }]}
          />
        </ProForm.Group>
      </ModalForm>
      ,
    </PageContainer>
  );
}
