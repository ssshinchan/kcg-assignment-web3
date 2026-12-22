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
  ProFormSelect,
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

import { useRef, useState } from "react";

//Query type detail
const queryTypeAPI = "/api/system/dict/type";
//Query all type list
const queryTypeListAPI = "/api/system/dict/type/optionselect";
//Query table data API
const queryAPI = "/api/system/dict/data/list";
//Create data API
const newAPI = "/api/system/dict/data";
//Modify data API
const modifyAPI = "/api/system/dict/data";
//Query detail data API
const queryDetailAPI = "/api/system/dict/data";
//Delete API
const deleteAPI = "/api/system/dict/data";
//Export API
const exportAPI = "/api/system/dict/data/export";
//Export file prefix name
const exportFilePrefix = "data";

export default function DictData({ params }: { params: { dictid: string } }) {
  const { push } = useRouter();
  const isMobile = useResponsive().isMobile;

  const [defaultType, setDefaultType] = useState("");

  //Get the corresponding dict type value
  const getTypeData = async () => {
    const resp = await fetchApi(`${queryTypeAPI}/${params.dictid}`, push);
    if (resp != undefined) {
      if (searchTableFormRef.current) {
        searchTableFormRef.current.setFieldsValue({
          dictType: resp.data.dictType,
        });
      }

      setDefaultType(resp.data.dictType);
      return resp.data.dictType;
    }

    return "";
  };

  //Query dict type list
  const getTypeList = async () => {
    const dataArray: Array<any> = new Array<any>();
    const resp = await fetchApi(queryTypeListAPI, push);
    if (resp != undefined) {
      resp.data.forEach((item: any) => {
        const type = {
          label: item.dictName,
          value: item.dictType,
        };
        dataArray.push(type);
      });
    }

    return dataArray;
  };

  //Table column definitions
  const columns: ProColumns[] = [
    {
      title: "Dict Name",
      dataIndex: "dictType",
      valueType: "select",
      fieldProps: {
        allowClear: false,
      },
      request: getTypeList,
      hideInTable: true,
      order: 3,
    },
    {
      title: "Data Code",
      dataIndex: "dictCode",
      search: false,
    },
    {
      title: "Data Label",
      fieldProps: {
        placeholder: "Enter data label",
      },
      dataIndex: "dictLabel",
      order: 2,
      render: (_, record) => {
        const isTag = record.listClass === "";
        let tagColor = "default";
        if (record.listClass === "") {
          return _;
        } else {
          switch (record.listClass) {
            case "default":
              tagColor = "processing";
              break;
            case "primary":
              tagColor = "processing";
              break;
            case "success":
              tagColor = "success";
              break;
            case "info":
              tagColor = "default";
              break;
            case "warning":
              tagColor = "warning";
              break;
            case "danger":
              tagColor = "error";
              break;
            default:
              tagColor = "processing";
              break;
          }
          return (
            <Space>
              <Tag color={tagColor}>{_}</Tag>
            </Space>
          );
        }
      },
    },
    {
      title: "Data Value",
      dataIndex: "dictValue",
      search: false,
    },
    {
      title: "Data Sort",
      dataIndex: "dictSort",
      sorter: true,
      search: false,
    },
    {
      title: "Status",
      fieldProps: {
        placeholder: "Select data status",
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
      title: "Remark",
      dataIndex: "remark",
      search: false,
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

    //If default dict type is not provided, bind it
    if (!("dictType" in searchParams)) {
      const defaultType = await getTypeData();
      queryParams.append("dictType", defaultType);
    }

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
    const dictCode =
      record !== undefined ? record.dictCode : selectedRow.dictCode;

    operatRowData["dictCode"] = dictCode;

    setOperateRowData(operatRowData);

    if (dictCode !== undefined) {
      const body = await fetchApi(`${queryDetailAPI}/${dictCode}`, push);

      if (body !== undefined) {
        if (body.code == 200) {
          modifyFormRef?.current?.setFieldsValue({
            //Data to load into modify form
            dictType: body.data.dictType,
            dictLabel: body.data.dictLabel,
            dictValue: body.data.dictValue,
            dictSort: body.data.dictSort,
            status: body.data.status,
            listClass: body.data.listClass,
            cssClass: body.data.cssClass,
            remark: body.data.remark,
          });
        }
      }
    }
  };

  //Confirm modify data
  const executeModifyData = async (values: any) => {
    values["dictCode"] = operatRowData["dictCode"];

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
    const dictCode =
      record != undefined ? record.dictCode : selectedRowKeys.join(",");
    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: `Are you sure you want to delete dict data with code "${dictCode}"?`,
      onOk() {
        executeDeleteRow(dictCode);
      },
      onCancel() {},
    });
  };

  //Confirm delete selected data
  const executeDeleteRow = async (dictCode: any) => {
    const body = await fetchApi(`${deleteAPI}/${dictCode}`, push, {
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
    <PageContainer
      header={{
        title: "Dict Data",
        onBack(e) {
          push("/system/dict");
        },
      }}
    >
      <ProTable
        formRef={searchTableFormRef}
        rowKey="dictCode"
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
              title="Add Dict Data"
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
                  name="dictType"
                  label="Dict Type"
                  initialValue={defaultType}
                  disabled
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormText
                  width="md"
                  name="dictLabel"
                  label="Data Label"
                  rules={[{ required: true, message: "Please enter data label" }]}
                />
                <ProFormText
                  width="md"
                  name="dictValue"
                  label="Data Value"
                  rules={[{ required: true, message: "Please enter data value" }]}
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormDigit
                  fieldProps={{ precision: 0 }}
                  width="md"
                  name="dictSort"
                  initialValue="0"
                  label="Data Sort"
                  placeholder="Enter data sort"
                  rules={[{ required: true, message: "Please enter data sort" }]}
                />
                <ProFormRadio.Group
                  width="md"
                  name="status"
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
                  name="listClass"
                  label="Display Style"
                  valueEnum={{
                    default: {
                      text: "Default (default)",
                      status: "default",
                    },
                    primary: {
                      text: "Primary (primary)",
                      status: "primary",
                    },
                    success: {
                      text: "Success (success)",
                      status: "success",
                    },
                    info: {
                      text: "Info (info)",
                      status: "info",
                    },
                    warning: {
                      text: "Warning (warning)",
                      status: "warning",
                    },
                    danger: {
                      text: "Danger (danger)",
                      status: "danger",
                    },
                  }}
                />
                <ProFormText width="md" name="cssClass" label="Style Class" />
              </ProForm.Group>
              <ProFormTextArea
                name="remark"
                label="Remark"
                placeholder="Enter content"
              />
            </ModalForm>,
            <ModalForm
              key="modifymodal"
              title="Edit Dict Data"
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
                  name="dictType"
                  label="Dict Type"
                  disabled
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormText
                  width="md"
                  name="dictLabel"
                  label="Dict Label"
                  rules={[{ required: true, message: "Please enter dict label" }]}
                />
                <ProFormText
                  width="md"
                  name="dictValue"
                  label="Dict Value"
                  rules={[{ required: true, message: "Please enter dict value" }]}
                />
              </ProForm.Group>
              <ProForm.Group>
                <ProFormDigit
                  fieldProps={{ precision: 0 }}
                  width="md"
                  name="dictSort"
                  initialValue="0"
                  label="Display Sort"
                  placeholder="Enter display sort"
                  rules={[{ required: true, message: "Please enter display sort" }]}
                />
                <ProFormRadio.Group
                  width="md"
                  name="status"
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
                  name="listClass"
                  label="Display Style"
                  valueEnum={{
                    default: {
                      text: "Default (default)",
                      status: "default",
                    },
                    primary: {
                      text: "Primary (primary)",
                      status: "primary",
                    },
                    success: {
                      text: "Success (success)",
                      status: "success",
                    },
                    info: {
                      text: "Info (info)",
                      status: "info",
                    },
                    warning: {
                      text: "Warning (warning)",
                      status: "warning",
                    },
                    danger: {
                      text: "Danger (danger)",
                      status: "danger",
                    },
                  }}
                />
                <ProFormText width="md" name="cssClass" label="Style Class" />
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
