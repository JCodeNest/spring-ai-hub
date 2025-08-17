import React, { useState } from "react";
import { Select, Button, Popover, Typography, Space, Tag, theme, Tooltip } from "antd";
import { DownOutlined, SettingOutlined } from "@ant-design/icons";
import { useModelConfigContext } from "../../../../stores/modelConfig.store";
import { createStyles } from "antd-style";

const useStyle = createStyles(({ token, css }) => ({
  modelSelector: css`
    .ant-btn {
      height: 32px;
      display: flex;
      align-items: center;

      &:hover {
        background: ${token.colorFillQuaternary} !important;
        border-color: #eee3 !important;
        box-shadow: none !important;
        color: #0088a8 !important;
      }

      &:focus {
        background: ${token.colorBgElevated} !important;
        border-color: #eee3 !important;
        box-shadow: none !important;
        outline: none !important;
        color: #0088a8 !important;
      }

      &:active {
        background: ${token.colorFillQuaternary} !important;
        border-color: #eee3 !important;
        box-shadow: none !important;
        color: #0088a8 !important;
      }
    }
  `,
  popoverContent: css`
    width: 300px;
    max-height: 400px;
    overflow-y: auto;
    padding: 8px;

    .model-option {
      padding: 12px;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.2s;
      border: 1px solid transparent;
      margin-bottom: 4px;

      &:hover {
        background: ${token.colorFillQuaternary};
      }

      &.selected {
        background: ${token.colorPrimaryBg};
        border-color: ${token.colorPrimary};
      }

      &:last-child {
        margin-bottom: 0;
      }
    }

    .model-name {
      font-weight: 500;
      color: ${token.colorText};
      margin-bottom: 4px;
      display: flex;
      align-items: center;
      justify-content: space-between;
    }

    .model-desc {
      font-size: 12px;
      color: ${token.colorTextSecondary};
      line-height: 1.4;
    }
  `,
  currentModel: css`
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 14px;
    height: 100%;

    .model-name {
      font-weight: 400;
      max-width: 100px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  `,
}));

interface ModelSelectorProps {
  size?: "small" | "middle" | "large";
  onMouseEnter?: () => void;
  onMouseLeave?: () => void;
  showTooltip?: boolean;
}

const ModelSelector: React.FC<ModelSelectorProps> = ({
  size = "small",
  onMouseEnter,
  onMouseLeave,
  showTooltip = false
}) => {
  const { styles } = useStyle();
  const { currentModel, modelOptionList, chooseModel } = useModelConfigContext();
  const [open, setOpen] = useState(false);
  const { token } = theme.useToken();

  const handleModelSelect = (modelValue: string) => {
    chooseModel(modelValue);
    setOpen(false);
  };

  const getModelDisplayName = (modelName: string) => {
    // 简化模型名称显示
    if (modelName.includes("qwen")) {
      return modelName.replace("qwen-", "Qwen ");
    }
    if (modelName.includes("deepseek")) {
      return modelName.replace("deepseek-", "DeepSeek ");
    }
    return modelName;
  };

  const popoverContent = (
    <div className={styles.popoverContent}>
      <div style={{ marginBottom: 12, paddingLeft: 4 }}>
        <Typography.Text strong style={{ fontSize: 14 }}>
          选择模型
        </Typography.Text>
      </div>
      {modelOptionList.map((model) => (
        <div
          key={model.value}
          className={`model-option ${
            currentModel?.value === model.value ? "selected" : ""
          }`}
          onClick={() => handleModelSelect(model.value)}
        >
          <div className="model-name">
            <span>{getModelDisplayName(model.label)}</span>
            {currentModel?.value === model.value && (
              <Tag color="blue" size="small">
                当前
              </Tag>
            )}
          </div>
          {model.desc && (
            <div className="model-desc">{model.desc}</div>
          )}
        </div>
      ))}
    </div>
  );

  return (
    <div className={styles.modelSelector}>
      <Tooltip
        title="选择AI模型，不同模型有不同的能力特点"
        color="#0088a8"
        open={showTooltip && !open}
      >
        <div
          onMouseEnter={onMouseEnter}
          onMouseLeave={onMouseLeave}
        >
          <Popover
            content={popoverContent}
            trigger="click"
            open={open}
            onOpenChange={(newOpen) => {
              setOpen(newOpen);
              // 当Popover打开时，确保Tooltip关闭
              if (newOpen && onMouseLeave) {
                onMouseLeave();
              }
            }}
            placement="topLeft"
            overlayStyle={{ zIndex: 1050 }}
          >
            <Button
              type="text"
              style={{
                color: "#0088a8",
                background: token.colorBgElevated,
                border: "2px solid #eee3",
                height: "32px",
                display: "flex",
                alignItems: "center",
              }}
            >
              <div className={styles.currentModel}>
                <SettingOutlined style={{ fontSize: 14 }} />
                <span className="model-name">
                  {currentModel ? getModelDisplayName(currentModel.label) : "选择模型"}
                </span>
                <DownOutlined style={{ fontSize: 10 }} />
              </div>
            </Button>
          </Popover>
        </div>
      </Tooltip>
    </div>
  );
};

export default ModelSelector;
