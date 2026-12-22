"use client";

import { fetchApi } from "@/app/_modules/func";
import { PageContainer, ProCard } from "@ant-design/pro-components";
import { Statistic, Divider, Table, Spin } from "antd";
import type { TableProps } from "antd";
import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";

import {
  faMicrochip,
  faMemory,
  faServer,
  faMugHot,
  faHardDrive,
} from "@fortawesome/free-solid-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { Col, Row } from "@/node_modules/antd/es/index";

// Query API
const queryAPI = "/api/monitor/server";

export default function Server() {
  const { push } = useRouter();
  const [data, setData] = useState(undefined as any);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const columns: TableProps["columns"] = [
    {
      title: "Drive Path",
      dataIndex: "dirName",
      key: "dirName",
    },
    {
      title: "File System",
      dataIndex: "sysTypeName",
      key: "sysTypeName",
    },
    {
      title: "Drive Type",
      dataIndex: "typeName",
      key: "typeName",
    },
    {
      title: "Total Size",
      dataIndex: "total",
      key: "total",
    },
    {
      title: "Available Size",
      dataIndex: "free",
      key: "free",
    },
    {
      title: "Used Size",
      dataIndex: "used",
      key: "used",
    },
    {
      title: "Usage Percentage",
      dataIndex: "usage",
      key: "usage",
      render: (text) => <>{text}%</>,
    },
  ];

  // Query data
  const queryData = async () => {
    try {
      const body = await fetchApi(queryAPI, push);
      if (body !== undefined) {
        if (body.code == 200) {
          console.log("data:", body.data);
          setData(body.data);
        } else {
          setError(body.msg || "Failed to fetch server data");
        }
      }
    } catch (e) {
      setError("Failed to fetch server data");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    queryData();
  }, []);

  const decimalValue = (value: any) => Number(value).toFixed(2);

  return (
    <PageContainer title={false}>
      {loading ? (
        <div style={{ display: "flex", justifyContent: "center", alignItems: "center", height: "300px" }}>
          <Spin size="large" />
        </div>
      ) : error ? (
        <div style={{ display: "flex", justifyContent: "center", alignItems: "center", height: "300px", color: "#cf1322" }}>
          {error}
        </div>
      ) : data !== undefined ? (
        <ProCard gutter={[16, 16]} style={{ marginBlockStart: 16 }} wrap>
          <ProCard
            title={
              <>
                <FontAwesomeIcon icon={faMicrochip} />
                <span style={{ marginLeft: 6 }}>CPU</span>
              </>
            }
            direction="row"
            headerBordered
            bordered
            hoverable
          >
            <ProCard>
              <Statistic title="Core Count" value={data.cpu.cpuNum} />
            </ProCard>
            <Divider type="vertical" />
            <ProCard>
              <Statistic
                title="User Usage"
                value={`${Number(data.cpu.used).toFixed(2)}%`}
              />
            </ProCard>
            <Divider type="vertical" />
            <ProCard>
              <Statistic
                title="System Usage"
                value={`${Number(data.cpu.sys).toFixed(2)}%`}
              />
            </ProCard>
            <Divider type="vertical" />
            <ProCard>
              <Statistic
                title="Current Idle"
                value={`${Number(data.cpu.free).toFixed(2)}%`}
              />
            </ProCard>
          </ProCard>

          <ProCard
            title={
              <>
                <FontAwesomeIcon icon={faMemory} />
                <span style={{ marginLeft: 6 }}>Memory</span>
              </>
            }
            direction="row"
            headerBordered
            bordered
            hoverable
          >
            <ProCard title="Total Memory">
              <Statistic title="Memory" value={data.mem.total} suffix="G" />
              <Statistic title="JVM" value={data.jvm.total} suffix="M" />
            </ProCard>
            <ProCard title="Used Memory">
              <Statistic title="Memory" value={`${decimalValue(data.mem.used)}G`} />
              <Statistic title="JVM" value={`${decimalValue(data.jvm.used)}M`} />
            </ProCard>
            <ProCard title="Free Memory">
              <Statistic title="Memory" value={`${decimalValue(data.mem.free)}G`} />
              <Statistic title="JVM" value={`${decimalValue(data.jvm.free)}M`} />
            </ProCard>
            <ProCard title="Usage Rate">
              <Statistic
                title="Memory"
                value={`${decimalValue(data.mem.usage)}%`}
                valueStyle={{
                  color: data.mem.usage > 80 ? "#cf1322" : "inherit",
                }}
              />
              <Statistic
                title="JVM"
                value={`${decimalValue(data.jvm.usage)}%`}
                valueStyle={{
                  color: data.jvm.usage > 80 ? "#cf1322" : "inherit",
                }}
              />
            </ProCard>
          </ProCard>

          <ProCard
            title={
              <>
                <FontAwesomeIcon icon={faServer} />
                <span style={{ marginLeft: 6 }}>Server Info</span>
              </>
            }
            direction="row"
            headerBordered
            bordered
            hoverable
          >
            <ProCard>
              <Statistic title="Server Name" value={data.sys.computerName} />
            </ProCard>
            <ProCard>
              <Statistic title="Server IP" value={data.sys.computerIp} />
            </ProCard>
            <ProCard>
              <Statistic title="Operating System" value={data.sys.osName} />
            </ProCard>
            <ProCard>
              <Statistic title="System Architecture" value={data.sys.osArch} />
            </ProCard>
          </ProCard>

          <ProCard
            title={
              <>
                <FontAwesomeIcon icon={faMugHot} />
                <span style={{ marginLeft: 6 }}>JVM Info</span>
              </>
            }
            direction="column"
            headerBordered
            bordered
            hoverable
          >
            <Row gutter={[0, 16]}>
              <Col xs={24} sm={12}>
                <Statistic title="Name" value={data.jvm.name} />
              </Col>
              <Col xs={24} sm={12}>
                <Statistic title="Version" value={data.jvm.version} />
              </Col>
            </Row>
            <Row gutter={[0, 16]}>
              <Col xs={24} sm={12}>
                <Statistic title="Start Time" value={data.jvm.startTime} />
              </Col>
              <Col xs={24} sm={12}>
                <Statistic title="Run Time" value={data.jvm.runTime} />
              </Col>
            </Row>
            <Row gutter={[0, 16]}>
              <Col span={24}>
                <Statistic title="Install Path" value={data.jvm.home} />
              </Col>
            </Row>
            <Row gutter={[0, 16]}>
              <Col span={24}>
                <Statistic title="Project Path" value={data.sys.userDir} />
              </Col>
            </Row>
            <Row gutter={[0, 16]}>
              <Col span={24}>
                <Statistic title="Run Arguments" value={data.jvm.inputArgs} />
              </Col>
            </Row>
          </ProCard>

          <ProCard
            title={
              <>
                <FontAwesomeIcon icon={faHardDrive} />
                <span style={{ marginLeft: 6 }}>Disk Status</span>
              </>
            }
            headerBordered
            bordered
            hoverable
          >
            <Table
              columns={columns}
              dataSource={data.sysFiles}
              scroll={{ x: "max-content" }}
            />
          </ProCard>
        </ProCard>
      ) : null}
    </PageContainer>
  );
}
