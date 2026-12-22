"use client";

import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import { PageContainer, ProCard } from "@ant-design/pro-components";
import { fetchApi } from "@/app/_modules/func";

import {
  faServer,
  faChartPie,
  faGaugeHigh,
} from "@fortawesome/free-solid-svg-icons";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { Statistic, Col, Row, Flex } from "antd";

import { Chart as ChartJS, ArcElement, Tooltip, Legend } from "chart.js";
import { Doughnut } from "react-chartjs-2";

import CountUp from "react-countup";

import ReactSpeedometer from "react-d3-speedometer";

ChartJS.register(ArcElement, Tooltip, Legend);

// Query API
const queryAPI = "/api/monitor/cache";

// Chart related definitions
type ChartDataSet = {
  label: string;
  data: string[];
  backgroundColor: string[];
};

type ChartDataType = {
  labels: string[];
  datasets: Array<ChartDataSet>;
};

export default function Cache() {
  const { push } = useRouter();
  const [data, setData] = useState(undefined as any);
  const [commandChartData, setCommandChartData] = useState<ChartDataType>(
    {} as ChartDataType
  );

  // Query data
  const queryData = async () => {
    const body = await fetchApi(queryAPI, push);
    if (body !== undefined) {
      if (body.code == 200) {
        setData(body.data);
        parseCommandChart(body.data.commandStats);
      }
    }
  };

  // Process command chart data
  const parseCommandChart = (commandStats: any[]) => {
    const labels: Array<string> = new Array<string>();
    const datas: Array<string> = new Array<string>();

    commandStats.forEach((item) => {
      labels.push(item.name);
      datas.push(item.value);
    });

    const commandSet: ChartDataSet = {
      label: "Count",
      data: datas,
      backgroundColor: [
        "#66BB6A",
        "#FFA726",
        "#42A5F5",
        "#EC407A",
        "#78909C",
        "#FF7043",
        "#26A69A",
        "#9575CD",
        "#FFB74D",
      ],
    };

    const commandData: ChartDataType = {
      labels: labels,
      datasets: [commandSet],
    };

    setCommandChartData(commandData);
  };

  const options = {
    plugins: {
      tooltip: {
        callbacks: {
          label: function (context: any) {
            let label = context.dataset.label || "";
            if (label) {
              label += ": ";
            }

            label +=
              context.parsed +
              "(" +
              Math.round(
                (context.parsed * 100) /
                  context.dataset.data.reduce(
                    (a: string, b: string) => parseInt(a) + parseInt(b),
                    0
                  )
              ) +
              "%)";

            return label;
          },
        },
      },
    },
  };

  const speedParentRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    queryData();
    window.addEventListener("resize", handleResize);
    setDaynamicWidth();
    return () => {
      window.removeEventListener("resize", handleResize);
    };
  }, [speedParentRef]);

  // Number display animation effect
  const renderCountFormatter = (value: any) => {
    if (value === null || value === undefined || value === "") {
      return <CountUp end={0} separator="," />;
    }
    const numValue = typeof value === 'object' ? 0 : parseFloat(String(value));
    return <CountUp end={isNaN(numValue) ? 0 : numValue} separator="," />;
  };

  // Extra small screen boundary value
  const xsScreenWidth = 768;
  // Horizontal layout blank space width for two ProCards
  const spaceTotalWidth = 212;
  // Width occupied by expanded sidebar
  const siderExpand = 214;
  // Calculate initial speedometer width
  const setDaynamicWidth = () => {
    const screenWidth = window.innerWidth;
    if (screenWidth < xsScreenWidth) {
      const containerWidth =
        speedParentRef.current?.clientWidth || screenWidth - 64;
      setParentWidth(containerWidth);
    } else if (screenWidth >= xsScreenWidth) {
      setParentWidth((screenWidth - spaceTotalWidth - siderExpand) / 2);
    }
  };

  // Speedometer drawing width value
  const [speedWidth, setParentWidth] = useState(0);

  // Handle speedometer width dynamic change on screen resize
  const handleResize = () => {
    if (speedParentRef.current) {
      setParentWidth(speedParentRef.current.clientWidth);
    } else {
      console.log("no current");
    }
  };

  return (
    <PageContainer title={false}>
      {data !== undefined && (
        <>
          <ProCard
            title={
              <>
                <FontAwesomeIcon icon={faServer} />
                <span style={{ marginLeft: 6 }}>Basic Info</span>
              </>
            }
            direction="row"
            headerBordered
            bordered
            hoverable
          >
            <ProCard>
              <Statistic title="Redis Version" value={data.info.redis_version} />
              <Statistic
                title="Run Mode"
                value={data.info.redis_mode == "standalone" ? "Standalone" : "Cluster"}
              />
              <Statistic title="Port" value={String(data.info.tcp_port ?? "")} />
              <Statistic title="Clients" value={data.info.connected_clients ?? 0} formatter={(v) => renderCountFormatter(v)} />
            </ProCard>
            <ProCard>
              <Statistic title="Uptime (Days)" value={data.info.uptime_in_days ?? 0} formatter={(v) => renderCountFormatter(v)} />
              <Statistic title="Used Memory" value={data.info.used_memory_human} />
              <Statistic
                title="Used CPU"
                value={Number(data.info.used_cpu_user_children).toFixed(2)}
              />
              <Statistic title="Memory Config" value={data.info.maxmemory_human} />
            </ProCard>
            <ProCard>
              <Statistic
                title="AOF Enabled"
                value={data.info.aof_enabled == "0" ? "No" : "Yes"}
              />
              <Statistic
                title="RDB Status"
                value={data.info.rdb_last_bgsave_status}
              />
              <Statistic title="Key Count" value={data.dbSize ?? 0} formatter={(v) => renderCountFormatter(v)} />
              <Statistic
                title="Network In/Out"
                value={`${data.info.instantaneous_input_kbps}kps/${data.info.instantaneous_output_kbps}kps`}
              />
            </ProCard>
          </ProCard>
          <Row gutter={16} style={{ marginTop: 16 }}>
            <Col xs={24} lg={12}>
              <ProCard
                title={
                  <>
                    <FontAwesomeIcon icon={faChartPie} />
                    <span style={{ marginLeft: 6 }}>Command Stats</span>
                  </>
                }
                style={{ height: "100%" }}
                headerBordered
                bordered
                hoverable
              >
                <Flex justify="center">
                  <Doughnut data={commandChartData} options={options} />
                </Flex>
              </ProCard>
            </Col>
            <Col xs={24} lg={12}>
              <ProCard
                title={
                  <>
                    <FontAwesomeIcon icon={faGaugeHigh} />
                    <span style={{ marginLeft: 6 }}>Memory Info</span>
                  </>
                }
                style={{ height: "100%" }}
                headerBordered
                bordered
                hoverable
              >
                <Flex justify="center" ref={speedParentRef}>
                  <ReactSpeedometer
                    key={speedWidth}
                    width={speedWidth}
                    currentValueText={`Memory Usage: ${data.info.used_memory_human}`}
                    value={parseFloat(data.info.used_memory_human)}
                    needleColor="#1677ff"
                    segmentColors={[
                      "#82C182",
                      "#A3D972",
                      "#F5D061",
                      "#FF9933",
                      "#FF6666",
                    ]}
                  />
                </Flex>
              </ProCard>
            </Col>
          </Row>
        </>
      )}
    </PageContainer>
  );
}
