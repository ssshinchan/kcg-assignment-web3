"use client";

import { fetchApi } from "@/app/_modules/func";
import {
  DeleteOutlined,
  DownloadOutlined,
  ExclamationCircleFilled,
  ReloadOutlined,
} from "@ant-design/icons";
import type {
  ActionType,
  ProColumns,
  ProFormInstance,
} from "@ant-design/pro-components";
import { PageContainer, ProTable } from "@ant-design/pro-components";
import { Button, Modal, message } from "antd";
import { useRouter } from "next/navigation";

import { faToggleOff, faToggleOn } from "@fortawesome/free-solid-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";

import { useRef, useState } from "react";

// Query table data API
const queryAPI = "/api/monitor/operlog/list";
// Delete API
const deleteAPI = "/api/monitor/operlog";
// Export API
const exportAPI = "/api/monitor/operlog/export";
// Clear API
const cleanAPI = "/api/monitor/operlog/clean";

// Business type dictionary
const businessTypeDict: Record<number, string> = {
  0: "Other",
  1: "Create",
  2: "Update",
  3: "Delete",
};

// Status dictionary
const statusDict: Record<string, string> = {
  "0": "Normal",
  "1": "Exception",
};

export default function OperLog() {
  const { push } = useRouter();

  // Table column definitions
  const columns: ProColumns[] = [
    {
      title: "Log ID",
      dataIndex: "operId",
      valueType: "index",
      search: false,
      width: 80,
    },
    {
      title: "System Module",
      dataIndex: "title",
      ellipsis: true,
      search: false,
    },
    {
      title: "Operation Type",
      dataIndex: "businessType",
      search: false,
      valueEnum: businessTypeDict,
    },
    {
      title: "Operator",
      dataIndex: "operName",
      fieldProps: {
        placeholder: "Please enter operator",
      },
      order: 1,
    },
    {
      title: "Department",
      dataIndex: "deptName",
      search: false,
    },
    {
      title: "Host Address",
      dataIndex: "operIp",
      search: false,
    },
    {
      title: "Operation Location",
      dataIndex: "operLocation",
      search: false,
    },
    {
      title: "Operation Status",
      dataIndex: "status",
      search: false,
      valueEnum: statusDict,
    },
    {
      title: "Operation Time",
      dataIndex: "operTime",
      valueType: "dateTime",
      search: false,
      width: 180,
    },
    {
      title: "Duration",
      dataIndex: "costTime",
      search: false,
      render: (_, record: any) => `${record.costTime || 0}ms`,
    },
    {
      title: "Actions",
      key: "option",
      search: false,
      render: (_, record) => [
        <Button
          key="detailBtn"
          type="link"
          onClick={() => onClickDetailRow(record)}
        >
          Details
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
      ],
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

    return await fetchApi(`${queryAPI}?${queryParams}`, push);
  };

  // Details
  const onClickDetailRow = (record: any) => {
    Modal.info({
      title: "Operation Log Details",
      width: 700,
      content: (
        <div>
          <p><strong>Log ID:</strong>{record.operId}</p>
          <p><strong>System Module:</strong>{record.title}</p>
          <p><strong>Operation Type:</strong>{businessTypeDict[record.businessType] || "Other"}</p>
          <p><strong>Operator:</strong>{record.operName}</p>
          <p><strong>Department:</strong>{record.deptName}</p>
          <p><strong>Host Address:</strong>{record.operIp}</p>
          <p><strong>Operation Location:</strong>{record.operLocation}</p>
          <p><strong>Operation Status:</strong>{statusDict[record.status] || "Unknown"}</p>
          <p><strong>Operation Time:</strong>{record.operTime}</p>
          <p><strong>Duration:</strong>{record.costTime || 0}ms</p>
          <p><strong>Request Method:</strong>{record.method}</p>
          <p><strong>Request URL:</strong>{record.operUrl}</p>
          <p><strong>Operation Method:</strong>{record.method}</p>
          <p><strong>Request Parameters:</strong>
            <pre style={{ maxHeight: 200, overflow: 'auto', background: '#f5f5f5', padding: 10 }}>
              {record.operParam}
            </pre>
          </p>
          <p><strong>Response Result:</strong>
            <pre style={{ maxHeight: 200, overflow: 'auto', background: '#f5f5f5', padding: 10 }}>
              {record.jsonResult}
            </pre>
          </p>
          <p><strong>Error Message:</strong>{record.errorMsg}</p>
        </div>
      ),
    });
  };

  // Delete
  const onClickDeleteRow = (record: any) => {
    const operId = record.operId;
    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: `Are you sure you want to delete operation log with ID "${operId}"?`,
      onOk() {
        executeDeleteRow([operId]);
      },
      onCancel() {},
    });
  };

  // Execute delete
  const executeDeleteRow = async (operIds: number[]) => {
    const body = await fetchApi(`${deleteAPI}/${operIds.join(",")}`, push, {
      method: "DELETE",
    });
    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Deleted successfully");
        if (actionTableRef.current) {
          actionTableRef.current.reload();
        }
      } else {
        message.error(body.msg);
      }
    }
  };

  // Clear logs
  const onClickClean = () => {
    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: "Are you sure you want to clear all operation logs?",
      onOk() {
        executeClean();
      },
      onCancel() {},
    });
  };

  const executeClean = async () => {
    const body = await fetchApi(cleanAPI, push, {
      method: "DELETE",
    });
    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Cleared successfully");
        if (actionTableRef.current) {
          actionTableRef.current.reload();
        }
      } else {
        message.error(body.msg);
      }
    }
  };

  // Export
  const onClickExport = async () => {
    const body = await fetchApi(exportAPI, push);
    if (body !== undefined) {
      message.success("Exported successfully");
    }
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

  return (
    <PageContainer title={false}>
      <ProTable
        formRef={searchTableFormRef}
        rowKey="operId"
        scroll={{ x: "max-content" }}
        columns={columns}
        request={async (params: any, sorter: any, filter: any) => {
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
            <Button
              key="cleanBtn"
              danger
              icon={<DeleteOutlined />}
              onClick={onClickClean}
            >
              Clear All
            </Button>,
            <Button
              key="exportBtn"
              type="primary"
              icon={<DownloadOutlined />}
              onClick={onClickExport}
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
