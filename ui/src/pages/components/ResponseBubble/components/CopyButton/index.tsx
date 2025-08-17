import React, { useState } from "react";
import { CopyOutlined, ReloadOutlined, CheckOutlined } from "@ant-design/icons";
import { Button, Space, theme, Tooltip, message } from "antd";

const MessageFooter = (props: { value: string; onReload?: () => void }) => {
  const { token } = theme.useToken();
  const [copied, setCopied] = useState(false);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(props?.value);
      setCopied(true);
      message.success('已复制到剪贴板');
      setTimeout(() => setCopied(false), 2000);
    } catch (err) {
      console.error('Copy failed:', err);
      message.error('复制失败');
    }
  };

  return (
    <Space size={token.paddingXXS}>
      <Tooltip title={copied ? "已复制" : "复制内容"}>
        <Button
          color="default"
          variant="text"
          size="small"
          onClick={handleCopy}
          icon={copied ? <CheckOutlined /> : <CopyOutlined />}
          style={{
            color: copied ? token.colorSuccess : undefined
          }}
        />
      </Tooltip>
      {props.onReload && (
        <Tooltip title="重新生成">
          <Button
            color="default"
            variant="text"
            size="small"
            onClick={props.onReload}
            icon={<ReloadOutlined />}
          />
        </Tooltip>
      )}
    </Space>
  );
};

export default MessageFooter;
