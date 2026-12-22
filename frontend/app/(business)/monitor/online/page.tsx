"use client";

import { fetchApi } from "@/app/_modules/func";
import {
  DeleteOutlined,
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
const queryAPI = "/api/monitor/online/list";
// Force logout user API
const logoutAPI = "/api/monitor/online";

export default function Online() {
  const { push } = useRouter();

  // Table column definitions
  const columns: ProColumns[] = [
    {
      title: "No.",
      dataIndex: "index",
      valueType: "index",
    },
    {
      title: "Session ID",
      dataIndex: "tokenId",
      ellipsis: true,
      search: false,
    },
    {
      title: "Username",
      fieldProps: {
        placeholder: "Please enter username",
      },
      dataIndex: "userName",
      order: 1,
    },
    {
      title: "Department",
      dataIndex: "deptName",
      search: false,
    },
    {
      title: "IP Address",
      fieldProps: {
        placeholder: "Please enter IP address",
      },
      dataIndex: "ipaddr",
      order: 2,
    },
    {
      title: "Login Location",
      dataIndex: "loginLocation",
      search: false,
    },
    {
      title: "Browser",
      dataIndex: "browser",
      search: false,
    },
    {
      title: "Operating System",
      dataIndex: "os",
      search: false,
    },
    {
      title: "Login Time",
      dataIndex: "loginTime",
      valueType: "dateTime",
      search: false,
    },
    {
      title: "Actions",
      key: "option",
      search: false,
      render: (_, record) => [
        <Button
          key="deleteBtn"
          type="link"
          danger
          icon={<DeleteOutlined />}
          onClick={() => onClickLogoutRow(record)}
        >
          Force Logout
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

  // 3. Delete

  // Click delete button, show confirmation dialog
  const onClickLogoutRow = (record?: any) => {
    const tokenId = record.tokenId;
    Modal.confirm({
      title: "System Prompt",
      icon: <ExclamationCircleFilled />,
      content: `Are you sure you want to force logout user "${record.userName}"?`,
      onOk() {
        executeLogoutRow(tokenId);
      },
      onCancel() {},
    });
  };

  // Confirm force logout selected session
  const executeLogoutRow = async (tokenId: any) => {
    const body = await fetchApi(`${logoutAPI}/${tokenId}`, push, {
      method: "DELETE",
    });
    if (body !== undefined) {
      if (body.code == 200) {
        message.success("Force logout successful");

        // Refresh list
        if (actionTableRef.current) {
          actionTableRef.current.reload();
        }
      } else {
        message.error(body.msg);
      }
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
        rowKey="tokenId"
        scroll={{ x: "max-content" }}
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
          actions: [],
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
