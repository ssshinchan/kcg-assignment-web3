"use client";

import { fetchApi, fetchFile } from "@/app/_modules/func";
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
  ProFormRadio,
  ProFormText,
  ProFormTextArea,
  ProTable,
} from "@ant-design/pro-components";
import { Button, Dropdown, message, Modal, Space, Tag } from "antd";
import { useRouter } from "next/navigation";

import {
  faCheck,
  faDownload,
  faPenToSquare,
  faRotate,
  faToggleOff,
  faToggleOn,
  faXmark,
} from "@fortawesome/free-solid-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";

import { useRef, useState } from "react";

// Query table data API
const queryAPI = "/api/system/config/list";
// Create data API
const newAPI = "/api/system/config";
// Modify data API
const modifyAPI = "/api/system/config";
// Query detail data API
const queryDetailAPI = "/api/system/config";
// Delete API
const deleteAPI = "/api/system/config";
// Export API
const exportAPI = "/api/system/config/export";
// Export file prefix name
const exportFilePrefix = "config";
// Refresh cache API
const refreshAPI = "/api/system/config/refreshCache";

export default function Config() {
  const { push } = useRouter();
  const isMobile = useResponsive().isMobile;

  // Table column definitions
  const columns: ProColumns[] = [
    {
      title: "Config ID",
      dataIndex: "configId",
      search: false,
    },
    {
      title: "Config Name",
      fieldProps: {
        placeholder: "Please enter config name",
      },
      dataIndex: "configName",
      ellipsis: true,
      sorter: true,
      order: 4,
    },
    {
      title: "Config Key",
      fieldProps: {
        placeholder: "Please enter config key",
      },
      dataIndex: "configKey",
      ellipsis: true,
      order: 3,
    },
    {
      title: "Config Value",
      dataIndex: "configValue",
      ellipsis: true,
      search: false,
    },
    {
      title: "System Built-in",
      fieldProps: {
        placeholder: "Please select system built-in",
      },
      dataIndex: "configType",
      valueType: "select",
      render: (_, record) => {
        return (
          <Space>
            <Tag
              color={record.configType === "Y" ? "green" : "red"}
              icon={
                record.configType === "Y" ? (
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
        Y: {
          text: "Yes",
          status: "Y",
        },
        N: {
          text: "No",
          status: "N",
        },
      },
      order: 2,
    },
    {
      title: "Remark",
      dataIndex: "remark",
      ellipsis: true,
      search: false,
    },
    {
      title: "Create Time",
      dataIndex: "createTime",
      valueType: "dateTime",
      search: false,
    },
    {
      title: "Create Time",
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
                    onClick: () => onClickShowRowModifyModal(record),
                  },
                  {
                    key: "delete",
                    label: "Delete",
                    icon: <DeleteOutlined />,
                    danger: true,
                    onClick: () => onClickDeleteRow(record),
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
        // Desktop: show Edit/Delete buttons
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
            key="deleteBtn"
            type="link"
            danger
            icon={<DeleteOutlined />}
            onClick={() => onClickDeleteRow(record)}
          >
            Delete
          </Button>,
        ];
      },
    },
  ];

  // 0. Query table data
  const queryTableData = async (params: any, sorter: any, filter: any) => {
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

    const body = await fetchApi(`${queryAPI}?${queryParams}`, push);

    return body;
  };

  // 1. Create

  // Confirm create data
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
        return true;
      }

      message.error(body.msg);
      return false;
    }
    return false;
  };

  // 2. Modify

  // Whether to show modify dialog
  const [isShowModifyDataModal, setIsShowModifyDataModal] = useState(false);

  // Show modify dialog
  const onClickShowRowModifyModal = (record?: any) => {
    queryRowData(record);
    setIsShowModifyDataModal(true);
  };

  // Modify data form reference
  const modifyFormRef = useRef<ProFormInstance>();

  // Additional data for current operation
  const [operatRowData, setOperateRowData] = useState<{
    [key: string]: any;
  }>({});

  // Query and load detail data for modification
  const queryRowData = async (record?: any) => {
    const configId =
      record !== undefined ? record.configId : selectedRow.configId;

    operatRowData["configId"] = configId;

    setOperateRowData(operatRowData);

    if (configId !== undefined) {
      const body = await fetchApi(`${queryDetailAPI}/${configId}`, push);

      if (body !== undefined) {
        if (body.code == 200) {
          modifyFormRef?.current?.setFieldsValue({
            // Data to load into modify form
            configName: body.data.configName,
            configKey: body.data.configKey,
            configValue: body.data.configValue,
            configType: body.data.configType,
            remark: body.data.remark,
          });
        }
      }
    }
  };

  // Confirm modify data
  const executeModifyData = async (values: any) => {
    values["configId"] = operatRowData["configId"];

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
        // Refresh list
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

  // 3. Delete

  // Click delete button, show delete confirmation
  const onClickDeleteRow = (record?: any) => {
    const configId =
      record != undefined ? record.configId : selectedRowKeys.join(",");
    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: `Are you sure you want to delete config ID "${configId}"?`,
      onOk() {
        executeDeleteRow(configId);
      },
      onCancel() {},
    });
  };

  // Confirm delete selected data
  const executeDeleteRow = async (dictId: any) => {
    const body = await fetchApi(`${deleteAPI}/${dictId}`, push, {
      method: "DELETE",
    });
    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Deleted successfully");

        // Edit button back to disabled
        setRowCanModify(false);
        // Delete button back to disabled
        setRowCanDelete(false);
        // Reset selected row data to empty
        setSelectedRowKeys([]);
        // Refresh list
        if (actionTableRef.current) {
          actionTableRef.current.reload();
        }
      } else {
        message.error(body.msg);
      }
    }
  };

  // 4. Export

  // Export table data
  const exportTable = async () => {
    if (searchTableFormRef.current) {
      const formData = new FormData();

      const data = {
        pageNum: page,
        pageSize: pageSize,
        ...searchTableFormRef.current.getFieldsValue(),
      };

      Object.keys(data).forEach((key) => {
        if (data[key] !== undefined) {
          formData.append(key, data[key]);
        }
      });

      await fetchFile(
        exportAPI,
        push,
        {
          method: "POST",
          body: formData,
        },
        `${exportFilePrefix}_${new Date().getTime()}.xlsx`
      );
    }
  };

  // 5. Select row

  // Selected row operation
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [selectedRow, setSelectedRow] = useState(undefined as any);

  // Edit button enabled, only when row selected
  const [rowCanModify, setRowCanModify] = useState(false);

  // Delete button enabled, only when row selected
  const [rowCanDelete, setRowCanDelete] = useState(false);

  // ProTable rowSelection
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

    // Additional checkbox disable judgment
    // getCheckboxProps: (record) => ({
    //   disabled: record.userId == 1,
    // }),
  };

  // Search bar display status
  const [showSearch, setShowSearch] = useState(true);
  // Action object reference
  const actionTableRef = useRef<ActionType>();
  // Search form object reference
  const searchTableFormRef = useRef<ProFormInstance>();
  // Current page and page size
  const [page, setPage] = useState(1);
  const defaultPageSize = 10;
  const [pageSize, setPageSize] = useState(defaultPageSize);
  const pageChange = (page: number, pageSize: number) => {
    setPage(page);
    setPageSize(pageSize);
  };

  // Refresh cache
  const refreshCache = async () => {
    const body = await fetchApi(refreshAPI, push, {
      method: "DELETE",
    });

    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Refreshed successfully");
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
        rowKey="configId"
        scroll={{ x: "max-content" }}
        rowSelection={{
          selectedRowKeys,
          ...rowSelection,
        }}
        columns={columns}
        request={async (params: any, sorter: any, filter: any) => {
          // Form search items will be passed from params to backend API.
          const data = await queryTableData(params, sorter, filter);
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
        actionRef={actionTableRef}
        toolbar={{
          actions: [
            <ModalForm
              key="addmodal"
              title="Add Config"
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
              onFinish={executeAddData}
            >
              <ProForm.Group>
                <ProFormText
                  width="md"
                  name="configName"
                  label="Config Name"
                  placeholder="Please enter config name"
                  rules={[{ required: true, message: "Please enter config name" }]}
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormText
                  width="md"
                  name="configKey"
                  label="Config Key"
                  placeholder="Please enter config key"
                  rules={[{ required: true, message: "Please enter config key" }]}
                />
                <ProFormText
                  width="md"
                  name="configValue"
                  label="Config Value"
                  placeholder="Please enter config value"
                  rules={[{ required: true, message: "Please enter config value" }]}
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormRadio.Group
                  name="configType"
                  width="sm"
                  label="System Built-in"
                  initialValue="Y"
                  options={[
                    {
                      label: "Yes",
                      value: "Y",
                    },
                    {
                      label: "No",
                      value: "N",
                    },
                  ]}
                />
              </ProForm.Group>
              <ProFormTextArea
                name="remark"
                label="Remark"
                placeholder="Please enter content"
              />
            </ModalForm>,
            <ModalForm
              key="modifymodal"
              title="Edit Config"
              formRef={modifyFormRef}
              trigger={
                <Button
                  icon={<FontAwesomeIcon icon={faPenToSquare} />}
                  disabled={!rowCanModify}
                  onClick={() => onClickShowRowModifyModal()}
                >
                  Edit
                </Button>
              }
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
                <ProFormText
                  width="md"
                  name="configName"
                  label="Config Name"
                  placeholder="Please enter config name"
                  rules={[{ required: true, message: "Please enter config name" }]}
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormText
                  width="md"
                  name="configKey"
                  label="Config Key"
                  placeholder="Please enter config key"
                  rules={[{ required: true, message: "Please enter config key" }]}
                />
                <ProFormText
                  width="md"
                  name="configValue"
                  label="Config Value"
                  placeholder="Please enter config value"
                  rules={[{ required: true, message: "Please enter config value" }]}
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormRadio.Group
                  name="configType"
                  width="sm"
                  label="System Built-in"
                  initialValue="Y"
                  options={[
                    {
                      label: "Yes",
                      value: "Y",
                    },
                    {
                      label: "No",
                      value: "N",
                    },
                  ]}
                />
              </ProForm.Group>
              <ProFormTextArea
                name="remark"
                label="Remark"
                placeholder="Please enter content"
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
              key="export"
              type="primary"
              icon={<FontAwesomeIcon icon={faDownload} />}
              onClick={exportTable}
            >
              Export
            </Button>,
            <Button
              key="refresh"
              type="primary"
              icon={<FontAwesomeIcon icon={faRotate} />}
              onClick={refreshCache}
            >
              Refresh Cache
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
    </PageContainer>
  );
}
