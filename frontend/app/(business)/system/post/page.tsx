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
  ProFormDigit,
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
  faToggleOff,
  faToggleOn,
  faXmark,
} from "@fortawesome/free-solid-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";

import React, { useRef, useState } from "react";

//Query table data API
const queryAPI = "/api/system/post/list";
//Create data API
const newAPI = "/api/system/post";
//Modify data API
const modifyAPI = "/api/system/post";
//Query detail data API
const queryDetailAPI = "/api/system/post";
//Delete API
const deleteAPI = "/api/system/post";
//Export API
const exportAPI = "/api/system/post/export";
//Export file prefix name
const exportFilePrefix = "post";

export default function Post() {
  const { push } = useRouter();
  const isMobile = useResponsive().isMobile;

  //Table column definitions
  const columns: ProColumns[] = [
    {
      title: "Post ID",
      dataIndex: "postId",
      search: false,
    },
    {
      title: "Post Code",
      fieldProps: {
        placeholder: "Enter post code",
      },
      dataIndex: "postCode",
      ellipsis: true,
      order: 3,
    },
    {
      title: "Post Name",
      fieldProps: {
        placeholder: "Enter post name",
      },
      dataIndex: "postName",
      ellipsis: true,
      sorter: true,
      order: 2,
    },
    {
      title: "Post Order",
      dataIndex: "postSort",
      search: false,
      sorter: true,
    },
    {
      title: "Status",
      fieldProps: {
        placeholder: "Select post status",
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
      sorter: true,
      search: false,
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

  //0.Query table data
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

  //1.Create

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
  const onClickShowRowModifyModal = (record?: any) => {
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
  const queryRowData = async (record?: any) => {
    const postId = record !== undefined ? record.postId : selectedRow.postId;

    operatRowData["postId"] = postId;

    setOperateRowData(operatRowData);

    if (postId !== undefined) {
      const body = await fetchApi(`${queryDetailAPI}/${postId}`, push);

      if (body !== undefined) {
        if (body.code == 200) {
          modifyFormRef?.current?.setFieldsValue({
            //Data to load into modify form
            postName: body.data.postName,
            postCode: body.data.postCode,
            postSort: body.data.postSort,
            status: body.data.status,
            remark: body.data.remark,
          });
        }
      }
    }
  };

  //Confirm modify data
  const executeModifyData = async (values: any) => {
    values["postId"] = operatRowData["postId"];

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

  //3.Delete

  //Click delete button, show delete confirmation
  const onClickDeleteRow = (record?: any) => {
    const postId =
      record != undefined ? record.postId : selectedRowKeys.join(",");
    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: `Are you sure you want to delete post with ID "${postId}"?`,
      onOk() {
        executeDeleteRow(postId);
      },
      onCancel() {},
    });
  };

  //Confirm delete selected data
  const executeDeleteRow = async (postId: any) => {
    const body = await fetchApi(`${deleteAPI}/${postId}`, push, {
      method: "DELETE",
    });
    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Deleted successfully");

        //Modify button becomes unclickable
        setRowCanModify(false);
        //Delete button becomes unclickable
        setRowCanDelete(false);
        //Reset selected row data to empty
        setSelectedRowKeys([]);
        //Refresh list
        if (actionTableRef.current) {
          actionTableRef.current.reload();
        }
      } else {
        message.error(body.msg);
      }
    }
  };

  //4.Export

  //Export table data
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

  //5.Row selection

  //Selected row operations
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [selectedRow, setSelectedRow] = useState(undefined as any);

  //Modify button enabled only when row selected
  const [rowCanModify, setRowCanModify] = useState(false);

  //Delete button enabled only when row selected
  const [rowCanDelete, setRowCanDelete] = useState(false);

  //ProTable rowSelection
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

    //Additional checkbox disable logic
    // getCheckboxProps: (record) => ({
    //   disabled: record.userId == 1,
    // }),
  };

  //Search bar display state
  const [showSearch, setShowSearch] = useState(true);
  //Action object reference
  const actionTableRef = useRef<ActionType>();
  //Search form object reference
  const searchTableFormRef = useRef<ProFormInstance>();
  //Current page and page size
  const [page, setPage] = useState(1);
  const defaultPageSize = 10;
  const [pageSize, setPageSize] = useState(defaultPageSize);
  const pageChange = (page: number, pageSize: number) => {
    setPage(page);
    setPageSize(pageSize);
  };

  return (
    <PageContainer title={false}>
      <ProTable
        formRef={searchTableFormRef}
        rowKey="postId"
        scroll={{ x: "max-content" }}
        rowSelection={{
          selectedRowKeys,
          ...rowSelection,
        }}
        columns={columns}
        request={async (params: any, sorter: any, filter: any) => {
          // Form search items are passed from params to backend API.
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
              title="Add Post"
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
                  name="postName"
                  label="Post Name"
                  placeholder="Enter post name"
                  rules={[{ required: true, message: "Please enter post name" }]}
                />
                <ProFormText
                  width="md"
                  name="postCode"
                  label="Post Code"
                  placeholder="Enter post code"
                  rules={[{ required: true, message: "Please enter post code" }]}
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormDigit
                  fieldProps={{ precision: 0 }}
                  width="md"
                  name="postSort"
                  initialValue="0"
                  label="Post Order"
                  placeholder="Enter post order"
                  rules={[{ required: true, message: "Please enter post order" }]}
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
              <ProFormTextArea
                name="remark"
                label="Remark"
                placeholder="Enter content"
              />
            </ModalForm>,
            <ModalForm
              key="modifymodal"
              title="Edit Post"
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
                  name="postName"
                  label="Post Name"
                  placeholder="Enter post name"
                  rules={[{ required: true, message: "Please enter post name" }]}
                />
                <ProFormText
                  width="md"
                  name="postCode"
                  label="Post Code"
                  placeholder="Enter post code"
                  rules={[{ required: true, message: "Please enter post code" }]}
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormDigit
                  fieldProps={{ precision: 0 }}
                  width="md"
                  name="postSort"
                  initialValue="0"
                  label="Post Order"
                  placeholder="Enter post order"
                  rules={[{ required: true, message: "Please enter post order" }]}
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
