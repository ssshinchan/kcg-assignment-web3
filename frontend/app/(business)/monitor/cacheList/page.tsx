"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { ReloadOutlined, ClearOutlined } from "@ant-design/icons";
import {
  Row,
  Col,
  Tooltip,
  Table,
  Button,
  Form,
  Input,
  Flex,
  message,
} from "antd";
import { DeleteOutlined } from "@ant-design/icons";
import { PageContainer, ProCard } from "@ant-design/pro-components";
import {
  faFloppyDisk,
  faKey,
  faFileLines,
} from "@fortawesome/free-solid-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { fetchApi } from "@/app/_modules/func";

const { TextArea } = Input;

// Query cache API
const queryCacheAPI = "/api/monitor/cache/getNames";
// Delete specified cache API
const deleteCacheAPI = "/api/monitor/cache/clearCacheName";
// Query cache key API
const queryCacheKeyAPI = "/api/monitor/cache/getKeys";
// Query cache value API
const queryValueAPI = "/api/monitor/cache/getValue";
// Delete specified key API
const deleteKeyAPI = "/api/monitor/cache/clearCacheKey";
// Clear all cache API
const clearAPI = "/api/monitor/cache/clearCacheAll";

export default function CacheList() {
  const { push } = useRouter();

  // Cache list loading state
  const [isCacheLoading, setIsCacheLoading] = useState(false);

  // Cache data
  const [cacheData, setCacheData] = useState([]);

  // Query cache
  const queryCache = async () => {
    setIsCacheLoading(true);
    const body = await fetchApi(queryCacheAPI, push);
    if (body !== undefined) {
      if (body.code == 200) {
        setCacheData(body.data);
      }
    }
    setIsCacheLoading(false);
  };

  useEffect(() => {
    queryCache();
  }, []);

  // Cache column definitions
  const cacheColumns = [
    {
      title: "No.",
      key: "index",
      width: "60px",
      render: (text: any, record: any, index: number) => `${index + 1}`,
    },
    {
      title: "Cache Name",
      dataIndex: "cacheName",
      ellipsis: true,
    },
    {
      title: "Remark",
      dataIndex: "remark",
    },
    {
      title: "Actions",
      key: "action",
      render: (text: any, record: any) => [
        <Button
          key="deleteBtn"
          type="link"
          danger
          icon={<DeleteOutlined />}
          onClick={() => deleteCache(record.cacheName)}
        ></Button>,
      ],
    },
  ];

  // Cache list row click
  const cacheRowClick = (record: any, index: any) => {
    return {
      onMouseDown: (event: any) => {
        setSelectedCache(record.cacheName);
        queryKeys(record.cacheName);
      },
    };
  };

  // Delete specified cache
  const deleteCache = async (cacheName: string) => {
    const body = await fetchApi(`${deleteCacheAPI}/${encodeURIComponent(cacheName)}`, push, {
      method: "DELETE",
    });
    if (body != undefined) {
      if (body.code == 200) {
        message.success(`Cache [${cacheName}] cleared successfully`);
        queryCache();
      } else {
        message.error(body.msg);
      }
    }
  };

  // Selected cache
  const [selectedCache, setSelectedCache] = useState("");

  // Key list loading state
  const [isKeyLoading, setIsKeyLoading] = useState(false);

  // Key data
  const [keyData, setKeyData] = useState([]);

  // Query cache keys
  const queryKeys = async (cacheName?: string) => {
    if (cacheName === undefined) {
      if (selectedCache === "") {
        return;
      }
      cacheName = selectedCache;
    }

    setIsKeyLoading(true);
    const body = await fetchApi(`${queryCacheKeyAPI}/${cacheName}`, push);
    if (body !== undefined) {
      if (body.code == 200) {
        setKeyData(body.data);
      }
    }

    setIsKeyLoading(false);
  };

  // Key column definitions
  const keyColumns = [
    {
      title: "No.",
      key: "index",
      width: "60px",
      render: (text: any, record: any, index: number) => `${index + 1}`,
    },
    {
      title: "Cache Key",
      key: "key",
      ellipsis: true,
      render: (text: any, record: string) => record.split(":")[1],
    },
    {
      title: "Actions",
      key: "action",
      render: (text: any, record: any) => [
        <Button
          key="deleteBtn"
          type="link"
          danger
          icon={<DeleteOutlined />}
          onClick={() => deleteKey(record)}
        ></Button>,
      ],
    },
  ];

  // Key list row click
  const keyRowClick = (record: any, index: any) => {
    return {
      onClick: (event: any) => {
        queryValue(record);
      },
    };
  };

  // Delete specified key
  const deleteKey = async (key: string) => {
    const body = await fetchApi(`${deleteKeyAPI}/${key}`, push, {
      method: "DELETE",
    });
    if (body != undefined) {
      if (body.code == 200) {
        message.success(`Cache key [${key}] cleared successfully`);
        queryKeys();
      } else {
        message.error(body.msg);
      }
    }
  };

  // Cache value display form
  const [valueForm] = Form.useForm();

  // Query value
  const queryValue = async (key: any) => {
    const body = await fetchApi(
      `${queryValueAPI}/${selectedCache}/${key}`,
      push
    );

    if (body !== undefined) {
      if (body.code == 200) {
        valueForm?.setFieldsValue({
          cacheName: body.data.cacheName,
          cacheKey: body.data.cacheKey,
          cacheValue: body.data.cacheValue,
        });
      }
    }
  };

  // Clear all cache
  const clearCache = async () => {
    const body = await fetchApi(clearAPI, push, {
      method: "DELETE",
    });

    if (body !== undefined) {
      if (body.code == 200) {
        message.success("All cache cleared successfully");
      } else {
        message.error(body.msg);
      }
    } else {
      message.error("Failed to clear all cache");
    }
  };

  return (
    <PageContainer title={false}>
      <Flex justify="flex-end" style={{ marginBottom: 16 }}>
        <Tooltip title="Clear all cache">
          <Button
            icon={<ClearOutlined />}
            type="primary"
            onClick={clearCache}
          />
        </Tooltip>
      </Flex>
      <Row gutter={8}>
        <Col xs={24} lg={8}>
          <ProCard
            title={
              <>
                <FontAwesomeIcon icon={faFloppyDisk} />
                <span style={{ marginLeft: 6 }}>Cache List</span>
              </>
            }
            extra={
              <Tooltip title="Refresh">
                <a onClick={queryCache}>
                  <ReloadOutlined />
                </a>
              </Tooltip>
            }
            style={{ height: "100%" }}
            headerBordered
            bordered
            hoverable
          >
            <div style={{ overflowX: "auto" }}>
              <Table
                dataSource={cacheData}
                columns={cacheColumns}
                loading={isCacheLoading}
                onRow={cacheRowClick}
                scroll={{ x: "max-content" }}
              />
            </div>
          </ProCard>
        </Col>
        <Col xs={24} lg={8}>
          <ProCard
            title={
              <>
                <FontAwesomeIcon icon={faKey} />
                <span style={{ marginLeft: 6 }}>Key List</span>
              </>
            }
            extra={
              <Tooltip title="Refresh">
                <a onClick={() => queryKeys()}>
                  <ReloadOutlined />
                </a>
              </Tooltip>
            }
            style={{ height: "100%" }}
            headerBordered
            bordered
            hoverable
          >
            <div style={{ overflowX: "auto" }}>
              <Table
                dataSource={keyData}
                columns={keyColumns}
                loading={isKeyLoading}
                onRow={keyRowClick}
                scroll={{ x: "max-content" }}
              />
            </div>
          </ProCard>
        </Col>
        <Col xs={24} lg={8}>
          <ProCard
            title={
              <>
                <FontAwesomeIcon icon={faFileLines} />
                <span style={{ marginLeft: 6 }}>Cache Content</span>
              </>
            }
            style={{ height: "100%" }}
            headerBordered
            bordered
            hoverable
          >
            <Form layout="vertical" form={valueForm}>
              <Form.Item label="Cache Name" name="cacheName">
                <Input readOnly />
              </Form.Item>
              <Form.Item label="Cache Key" name="cacheKey">
                <Input readOnly />
              </Form.Item>
              <Form.Item label="Cache Content" name="cacheValue">
                <TextArea readOnly rows={8} />
              </Form.Item>
            </Form>
          </ProCard>
        </Col>
      </Row>
    </PageContainer>
  );
}
