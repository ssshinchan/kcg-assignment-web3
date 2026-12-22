"use client";

import { BellOutlined, LoadingOutlined, UserOutlined, ClockCircleOutlined } from "@ant-design/icons";
import { Badge, Dropdown, Modal, Tag, Spin, Empty, Button } from "antd";
import type { MenuProps } from "antd";
import { useState, useEffect } from "react";
import { fetchApi } from "../../_modules/func";

interface NoticeItem {
  noticeId: number;
  noticeTitle: string;
  noticeType: string;
  status: string;
  createBy: string;
  createTime: string;
  isRead: boolean;
  noticeContent?: string;
}

export default function HeaderNotice() {
  const [noticeList, setNoticeList] = useState<NoticeItem[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [loading, setLoading] = useState(false);
  const [previewVisible, setPreviewVisible] = useState(false);
  const [previewNotice, setPreviewNotice] = useState<NoticeItem | null>(null);
  const [previewContent, setPreviewContent] = useState("");
  const [previewLoading, setPreviewLoading] = useState(false);

  // Load notice list
  const loadNoticeTop = async () => {
    setLoading(true);
    try {
      const res = await fetchApi("/api/system/notice/listTop", undefined);
      if (res && res.data) {
        setNoticeList(res.data);
        setUnreadCount(res.unreadCount || 0);
      }
    } catch (e) {
      console.error("Failed to load notices", e);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadNoticeTop();
  }, []);

  // Mark notice as read
  const markAsRead = async (noticeId: number) => {
    try {
      await fetchApi("/api/system/notice/markRead?noticeId=" + noticeId, undefined, {
        method: "POST",
      });
    } catch (e) {
      console.error("Failed to mark as read", e);
    }
  };

  // Mark all as read
  const markAllAsRead = async () => {
    const ids = noticeList.map((n) => n.noticeId).join(",");
    if (!ids) return;
    try {
      await fetchApi("/api/system/notice/markReadAll?ids=" + ids, undefined, {
        method: "POST",
      });
      setNoticeList(noticeList.map((n) => ({ ...n, isRead: true })));
      setUnreadCount(0);
    } catch (e) {
      console.error("Failed to mark all as read", e);
    }
  };

  // Preview notice detail
  const previewNoticeDetail = async (item: NoticeItem) => {
    if (!item.isRead) {
      markAsRead(item.noticeId);
      setNoticeList(
        noticeList.map((n) =>
          n.noticeId === item.noticeId ? { ...n, isRead: true } : n
        )
      );
      setUnreadCount(Math.max(0, unreadCount - 1));
    }
    setPreviewNotice(item);
    setPreviewVisible(true);
    setPreviewLoading(true);
    try {
      const res = await fetchApi(`/api/system/notice/${item.noticeId}`, undefined);
      if (res && res.data) {
        setPreviewContent(res.data.noticeContent || "");
      }
    } catch (e) {
      console.error("Failed to load notice detail", e);
    } finally {
      setPreviewLoading(false);
    }
  };

  // Dropdown menu content
  const dropdownContent = (
    <div
      style={{
        width: 320,
        maxHeight: 400,
        overflow: "auto",
        backgroundColor: "var(--ant-color-bg-container)",
        borderRadius: 8,
        boxShadow: "0 6px 16px 0 rgba(0, 0, 0, 0.08), 0 3px 6px -4px rgba(0, 0, 0, 0.12), 0 9px 28px 8px rgba(0, 0, 0, 0.05)",
      }}
    >
      <div
        style={{
          display: "flex",
          alignItems: "center",
          justifyContent: "space-between",
          padding: "10px 14px",
          background: "var(--ant-color-bg-layout)",
          borderBottom: "1px solid var(--ant-color-border)",
          fontWeight: 600,
        }}
      >
        <span>Notice & Announcement</span>
        {noticeList.length > 0 && (
          <Button
            type="link"
            size="small"
            onClick={(e) => {
              e.stopPropagation();
              markAllAsRead();
            }}
          >
            Mark all read
          </Button>
        )}
      </div>
      {loading ? (
        <div style={{ padding: 24, textAlign: "center" }}>
          <Spin indicator={<LoadingOutlined spin />} />
        </div>
      ) : noticeList.length === 0 ? (
        <div style={{ padding: 24, textAlign: "center" }}>
          <Empty description="No notices" image={Empty.PRESENTED_IMAGE_SIMPLE} />
        </div>
      ) : (
        noticeList.map((item) => (
          <div
            key={item.noticeId}
            onClick={() => previewNoticeDetail(item)}
            style={{
              display: "flex",
              alignItems: "center",
              gap: 8,
              padding: "10px 14px",
              borderBottom: "1px solid var(--ant-color-border-secondary)",
              cursor: "pointer",
              opacity: item.isRead ? 0.5 : 1,
              transition: "background 0.15s",
            }}
            onMouseEnter={(e) => {
              e.currentTarget.style.background = "var(--ant-color-bg-text-hover)";
            }}
            onMouseLeave={(e) => {
              e.currentTarget.style.background = "transparent";
            }}
          >
            <Tag
              color={item.noticeType === "1" ? "orange" : "green"}
              style={{ flexShrink: 0 }}
            >
              {item.noticeType === "1" ? "Notice" : "Announcement"}
            </Tag>
            <span
              style={{
                flex: 1,
                overflow: "hidden",
                whiteSpace: "nowrap",
                textOverflow: "ellipsis",
                fontSize: 13,
              }}
            >
              {item.noticeTitle}
            </span>
            <span style={{ fontSize: 11, color: "#999", flexShrink: 0 }}>
              {item.createTime?.substring(0, 10)}
            </span>
          </div>
        ))
      )}
    </div>
  );

  return (
    <>
      <Dropdown
        dropdownRender={() => dropdownContent}
        trigger={["click"]}
        placement="bottomRight"
      >
        <div
          style={{
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            height: "100%",
            padding: "0 8px",
            cursor: "pointer",
          }}
        >
          <Badge count={unreadCount} size="small" offset={[-2, 2]}>
            <BellOutlined style={{ fontSize: 18, color: "var(--ant-primary-color)" }} />
          </Badge>
        </div>
      </Dropdown>

      <Modal
        open={previewVisible}
        title={previewNotice?.noticeTitle}
        onCancel={() => setPreviewVisible(false)}
        footer={null}
        width={680}
      >
        {previewNotice && (
          <div style={{ marginBottom: 16, display: "flex", alignItems: "center", gap: 16 }}>
            <Tag color={previewNotice.noticeType === "1" ? "orange" : "green"}>
              {previewNotice.noticeType === "1" ? "Notice" : "Announcement"}
            </Tag>
            <span style={{ display: "flex", alignItems: "center", gap: 4, color: "#888", fontSize: 12 }}>
              <UserOutlined /> {previewNotice.createBy}
            </span>
            <span style={{ display: "flex", alignItems: "center", gap: 4, color: "#888", fontSize: 12 }}>
              <ClockCircleOutlined /> {previewNotice.createTime}
            </span>
          </div>
        )}
        <div
          style={{
            height: 1,
            background: "linear-gradient(to right, transparent, #e2e8f0, transparent)",
            marginBottom: 16,
          }}
        />
        {previewLoading ? (
          <div style={{ textAlign: "center", padding: 24 }}>
            <Spin />
          </div>
        ) : (
          <div
            dangerouslySetInnerHTML={{ __html: previewContent }}
            style={{
              fontSize: 14,
              lineHeight: 1.85,
              wordBreak: "break-word",
            }}
          />
        )}
      </Modal>
    </>
  );
}
