"use client";

import {
  MailOutlined,
  UserOutlined,
  IdcardOutlined,
  CodeOutlined,
  DesktopOutlined,
  DatabaseOutlined,
  SecurityScanOutlined,
  ApiOutlined,
  CheckCircleOutlined,
} from "@ant-design/icons";
import { Typography, Card, Row, Col, Divider, Space } from "antd";

const { Title, Paragraph, Text } = Typography;

export default function AboutPage() {
  return (
    <div className="about-wrapper">
      <div className="about-container">
        {/* Header Section */}
        <div className="about-header">
          <div className="header-icon">
            <CodeOutlined />
          </div>
          <Title level={2} className="header-title">
            Enterprise Web Application Development Platform
          </Title>
          <Paragraph className="header-subtitle">
            A comprehensive full-stack web application built with modern
            technologies for enterprise-level solutions
          </Paragraph>
        </div>

        {/* Contact Information Card */}
        <Card className="info-card" bordered={false}>
          <Title level={4} className="card-title">
            <UserOutlined /> Contact Information
          </Title>
          <Divider />
          <Row gutter={[24, 16]}>
            <Col xs={24} sm={12} md={8}>
              <Space direction="vertical" size="small" className="info-item">
                <Text type="secondary">
                  <UserOutlined /> Name
                </Text>
                <Text strong className="info-value">
                  Shen Pu-Ming (瀋普銘)
                </Text>
              </Space>
            </Col>
            <Col xs={24} sm={12} md={8}>
              <Space direction="vertical" size="small" className="info-item">
                <Text type="secondary">
                  <IdcardOutlined /> Student ID
                </Text>
                <Text strong className="info-value">
                  M25W7497
                </Text>
              </Space>
            </Col>
            <Col xs={24} sm={12} md={8}>
              <Space direction="vertical" size="small" className="info-item">
                <Text type="secondary">
                  <MailOutlined /> Email
                </Text>
                <Text strong className="info-value">
                  <a href="mailto:st252558@m2.kcg.edu" className="email-link">
                    st252558@m2.kcg.edu
                  </a>
                </Text>
              </Space>
            </Col>
          </Row>
        </Card>

        {/* About Project Section */}
        <Card className="info-card" bordered={false}>
          <Title level={4} className="card-title">
            <DesktopOutlined /> About This Project
          </Title>
          <Divider />
          <Paragraph className="project-description">
            This project is an enterprise-level web application development
            platform designed to demonstrate modern full-stack development
            practices. It integrates user management, role-based access control,
            system monitoring, and various business modules with a clean,
            responsive user interface.
          </Paragraph>
          <Paragraph className="project-description">
            The platform follows industry-standard architectural patterns
            including MVC design, RESTful API design, and secure authentication
            mechanisms, making it suitable for educational purposes and as a
            foundation for real-world enterprise applications.
          </Paragraph>
        </Card>

        {/* Technology Stack */}
        <Card className="info-card" bordered={false}>
          <Title level={4} className="card-title">
            <CodeOutlined /> Technology Stack
          </Title>
          <Divider />
          <Row gutter={[16, 16]}>
            <Col xs={24} sm={12} md={6}>
              <div className="tech-item">
                <div className="tech-icon backend">
                  <CodeOutlined />
                </div>
                <Text strong>Backend</Text>
                <Text type="secondary">Kotlin + Spring Boot</Text>
              </div>
            </Col>
            <Col xs={24} sm={12} md={6}>
              <div className="tech-item">
                <div className="tech-icon frontend">
                  <DesktopOutlined />
                </div>
                <Text strong>Frontend</Text>
                <Text type="secondary">Next.js + Ant Design</Text>
              </div>
            </Col>
            <Col xs={24} sm={12} md={6}>
              <div className="tech-item">
                <div className="tech-icon database">
                  <DatabaseOutlined />
                </div>
                <Text strong>Database</Text>
                <Text type="secondary">MySQL + Redis</Text>
              </div>
            </Col>
            <Col xs={24} sm={12} md={6}>
              <div className="tech-item">
                <div className="tech-icon security">
                  <SecurityScanOutlined />
                </div>
                <Text strong>Security</Text>
                <Text type="secondary">Spring Security + JWT</Text>
              </div>
            </Col>
          </Row>
        </Card>

        {/* Key Features */}
        <Card className="info-card" bordered={false}>
          <Title level={4} className="card-title">
            <ApiOutlined /> Key Features
          </Title>
          <Divider />
          <Row gutter={[16, 12]}>
            {[
              "User Management with CRUD Operations",
              "Role-Based Access Control (RBAC)",
              "Dynamic Menu & Permission Management",
              "Department & Organization Structure",
              "System & Server Monitoring",
              "Operation & Login Log Tracking",
              "Responsive Design for All Devices",
              "Redis Cache Management",
              "Interactive Charts & Dashboard",
              "File Upload & Export Functionality",
            ].map((feature, index) => (
              <Col xs={24} sm={12} md={8} key={index}>
                <div className="feature-item">
                  <CheckCircleOutlined className="feature-icon" />
                  <Text>{feature}</Text>
                </div>
              </Col>
            ))}
          </Row>
        </Card>
      </div>

      <style jsx>{`
        .about-wrapper {
          min-height: calc(100vh - 160px);
          padding: 24px;
          background: #f5f7fa;
        }

        .about-container {
          max-width: 1200px;
          margin: 0 auto;
          display: flex;
          flex-direction: column;
          gap: 24px;
        }

        .about-header {
          text-align: center;
          padding: 40px 20px;
          background: #ffffff;
          border-radius: 16px;
          border: 1px solid #e8e8e8;
        }

        .header-icon {
          display: inline-flex;
          align-items: center;
          justify-content: center;
          width: 72px;
          height: 72px;
          border-radius: 50%;
          background: #f0f5ff;
          font-size: 32px;
          color: #1677ff;
          margin-bottom: 16px;
        }

        .header-title {
          color: #1f1f1f !important;
          margin-bottom: 8px !important;
          font-weight: 600 !important;
        }

        .header-subtitle {
          color: #666666 !important;
          margin-bottom: 0 !important;
          font-size: 16px;
        }

        .info-card {
          border-radius: 12px;
          border: 1px solid #e8e8e8;
          box-shadow: none;
          transition: box-shadow 0.3s ease;
        }

        .info-card:hover {
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
        }

        .card-title {
          margin-bottom: 0 !important;
          display: flex;
          align-items: center;
          gap: 8px;
          color: #1f1f1f;
        }

        .info-item {
          width: 100%;
        }

        .info-value {
          font-size: 15px;
        }

        .email-link {
          color: #1677ff;
          text-decoration: none;
        }

        .email-link:hover {
          text-decoration: underline;
        }

        .project-description {
          font-size: 15px;
          line-height: 1.8;
          margin-bottom: 12px;
          color: #444444;
        }

        .tech-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 8px;
          padding: 20px;
          border-radius: 12px;
          background: #fafafa;
          text-align: center;
          border: 1px solid #f0f0f0;
          transition: border-color 0.3s ease;
        }

        .tech-item:hover {
          border-color: #d9d9d9;
        }

        .tech-icon {
          display: flex;
          align-items: center;
          justify-content: center;
          width: 48px;
          height: 48px;
          border-radius: 12px;
          font-size: 24px;
          color: white;
        }

        .tech-icon.backend {
          background: #1677ff;
        }

        .tech-icon.frontend {
          background: #13c2c2;
        }

        .tech-icon.database {
          background: #52c41a;
        }

        .tech-icon.security {
          background: #722ed1;
        }

        .feature-item {
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 8px 12px;
          border-radius: 8px;
          transition: background 0.2s ease;
        }

        .feature-item:hover {
          background: #f5f5f5;
        }

        .feature-icon {
          color: #1677ff;
          font-size: 16px;
        }

        @media (max-width: 768px) {
          .about-header {
            padding: 30px 16px;
          }

          .header-icon {
            width: 56px;
            height: 56px;
            font-size: 24px;
          }

          .tech-item {
            padding: 16px;
          }
        }

        @media (max-width: 576px) {
          .about-wrapper {
            padding: 16px;
          }

          .about-header {
            padding: 24px 12px;
          }

          .header-title {
            font-size: 20px !important;
          }

          .header-subtitle {
            font-size: 14px !important;
          }
        }
      `}</style>
    </div>
  );
}
