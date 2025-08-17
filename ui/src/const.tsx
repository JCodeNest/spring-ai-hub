import {
  GlobalOutlined,
  ThunderboltOutlined,
  RobotFilled,
  UserOutlined,
} from "@ant-design/icons";
import React from "react";
import DocSummaryPage from "./pages/DocSummaryPage";
import FunctionCallingPage from "./pages/FunctionCallingPage";
import ImageGenPage from "./pages/ImageGenPage";
import McpPage from "./pages/McpPage";
import MultiModalPage from "./pages/MultiModalPage";
import RagPage from "./pages/RagPage";
import { Bubble } from "@ant-design/x";
import { Tag, Typography, Image, GetProp } from "antd";
import ReactMarkdown from "react-markdown";
import ChatPage from "./pages/ChatPage";
import { MenuPage } from "./stores/functionMenu.store";
import AnimatedSection from "./pages/components/AnimatedSection";

export const BASE_URL = "/api/v1";
export const DEFAULT_MODEL = "qwen-plus";
export const MAX_IMAGE_SIZE = 2048;

export const pageComponents = {
  [MenuPage.Chat]: ChatPage,
  [MenuPage.ImageGen]: ImageGenPage,
  [MenuPage.DocSummary]: DocSummaryPage,
  [MenuPage.MultiModal]: MultiModalPage,
  [MenuPage.ToolCalling]: FunctionCallingPage,
  [MenuPage.Rag]: RagPage,
  [MenuPage.Mcp]: McpPage,
  // [MenuPage.MoreExamples]: McpPage, // 暂时使用 McpPage 作为占位
} as const;

// 按钮配置列表
export const actionButtonConfig = [
  {
    key: "onlineSearch",
    label: "在线搜索",
    icon: <GlobalOutlined />,
    styleClass: "searchButton",
    baseColor: "#4096ff",
    bgColor: "#e6f4ff",
    activeColor: "#1677ff",
    description: "使用网络搜索获取最新信息",
    tipTitle: "在线搜索默认模型为 DeepSeek-R1.",
  },
  {
    key: "deepThink",
    label: "深度思考",
    icon: <ThunderboltOutlined />,
    styleClass: "thinkButton",
    baseColor: "#9254de",
    bgColor: "#f9f0ff",
    activeColor: "#722ed1",
    description: "深度分析问题并给出详细回答",
    tipTitle: "深度思考模型可以任意选择，各个模型输出效果有差异.",
  },
];





export const defaultKey = Date.now().toString();
export const defaultConversationsItems = [
  {
    key: defaultKey,
    label: (
      <span>
        对话 1
        <Tag style={{ marginLeft: 8 }} color="green">
          {DEFAULT_MODEL}
        </Tag>
      </span>
    ),
  },
];

export const aiConfig = {
  placement: "start" as "start" | "end",
  avatar: {
    icon: <RobotFilled />,
  },
  styles: {
    content: {
      borderRadius: 16,
    },
  },
  messageRender: (content: string) => (
    <Typography>
      <ReactMarkdown>{content}</ReactMarkdown>
    </Typography>
  ),
};

export const roles: GetProp<typeof Bubble.List, "roles"> = {
  ai: {
    typing: { step: 5, interval: 20 },
    ...aiConfig,
  },
  aiHistory: {
    ...aiConfig,
  },
  local: {
    placement: "end",
    variant: "shadow",
    avatar: {
      icon: <UserOutlined />,
    },
  },
  file: {
    placement: "end",
    variant: "borderless",
    messageRender: (base64: string) => {
      return (
        <Image src={base64} style={{ maxHeight: 250, paddingRight: 32 }} />
      );
    },
    avatar: <></>,
  },
};

export const conversationsMap: Record<
  string,
  {
    model: string;
    messages: any[];
    params: { onlineSearch: boolean; deepThink: boolean };
  }
> = {};

// 默认会话界面
export const PlaceholderNode = ({ className }: { className?: string }) => {
  return (
    <AnimatedSection>
      <div className={className}>
        <div style={{
          display: 'flex',
          alignItems: 'center',
          gap: '20px',
          justifyContent: 'center',
        }}>
          <Image src="/logo.png" preview={false} style={{ width: 80, height: 80, flexShrink: 0 }} />
          <div style={{ textAlign: 'left' }}>
            <h1 style={{
              fontSize: 24,
              fontWeight: 600,
              margin: '0 0 8px 0',
              color: 'inherit'
            }}>
              你好，我是 JCode AI Hub
            </h1>
            <p style={{
              fontSize: 16,
              maxWidth: "600px",
              margin: 0,
              lineHeight: 1.5,
              opacity: 0.8
            }}>
              一个基于 Spring AI 框架构建的 AI 助手，专注于解决邬扒皮的各种问题。
            </p>
          </div>
        </div>
      </div>
    </AnimatedSection>
  );
};