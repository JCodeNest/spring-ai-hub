import {
  DeleteOutlined,
  EditOutlined,
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  CheckOutlined,
  CloseOutlined,
  FormOutlined,
  DingdingOutlined,
  WechatWorkOutlined,
  SearchOutlined,
  PlusOutlined,
  MoreOutlined,
  ExportOutlined,
  DownloadOutlined,
} from "@ant-design/icons";
import {
  Button,
  message,
  Space,
  Typography,
  Input,
  Tooltip,
  Modal,
  Image,
  Dropdown,
  MenuProps,
} from "antd";
import React, { useEffect, useState, useRef } from "react";
import { useStyle } from "./style";
import { useModelConfigContext } from "../../../stores/modelConfig.store";
import {
  Conversation,
  useConversationContext,
} from "../../../stores/conversation.store";
import { functionMenuItems } from "./const";
import {
  useFunctionMenuStore,
  MenuPage,
} from "../../../stores/functionMenu.store";
import { useNavigate } from "react-router-dom";
import { FunctionMenuItem } from "../../../types";

export interface ConversationItem {
  key: string;
  label: React.ReactNode;
}

const FunctionMenu = () => {
  const { styles } = useStyle();
  const { menuCollapsed, toggleMenuCollapsed } = useFunctionMenuStore();
  const {
    conversations,
    activeConversation,
    chooseActiveConversation,
    deleteConversation,
    clearActiveConversation,
    updateConversationTitle,
    updateActiveConversation,
    createConversation,
  } = useConversationContext();
  const { initModelOptionList } = useModelConfigContext();
  const { chooseActiveMenuPage } = useFunctionMenuStore();
  const navigate = useNavigate();
  const [editingConversationId, setEditingConversationId] = useState<
    string | null
  >(null);
  const [editingTitle, setEditingTitle] = useState("");
  const inputRef = useRef<any>(null);
  const [isDingTalkModalOpen, setIsDingTalkModalOpen] = useState(false);
  const [isWeChatModalOpen, setIsWeChatModalOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [isSearchFocused, setIsSearchFocused] = useState(false);
  const [isSearchModalOpen, setIsSearchModalOpen] = useState(false);
  const searchInputRef = useRef<any>(null);
  const modalSearchInputRef = useRef<any>(null);

  useEffect(() => {
    initModelOptionList();
  }, []);

  // 搜索快捷键处理
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if ((e.metaKey || e.ctrlKey) && e.key === 'k') {
        e.preventDefault();
        setIsSearchModalOpen(true);
      }
      if (e.key === 'Escape' && isSearchModalOpen) {
        setIsSearchModalOpen(false);
        setSearchQuery("");
      }
    };

    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [isSearchModalOpen]);

  // 过滤对话列表
  const filteredConversations = conversations.filter(conversation =>
    conversation.title.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const handleNewChat = () => {
    const newConversation = createConversation("chat");
    if (newConversation) {
      chooseActiveConversation(newConversation.id);
      navigate(`/chat/${newConversation.id}`);
    }
  };

  const handleSearchModalOpen = () => {
    setIsSearchModalOpen(true);
    // 延迟聚焦，确保Modal已经渲染
    setTimeout(() => {
      modalSearchInputRef.current?.focus();
    }, 100);
  };

  const handleSearchConversationSelect = (conversation: any) => {
    setIsSearchModalOpen(false);
    setSearchQuery("");
    onConversationClick(conversation.id);
  };

  // 导出聊天记录
  const exportConversation = (conversation: any) => {
    try {
      const exportData = {
        title: conversation.title,
        id: conversation.id,
        type: conversation.type,
        createdAt: new Date(conversation.createdAt).toLocaleString(),
        messages: conversation.messages || []
      };

      const jsonString = JSON.stringify(exportData, null, 2);
      const blob = new Blob([jsonString], { type: 'application/json' });
      const url = URL.createObjectURL(blob);

      const link = document.createElement('a');
      link.href = url;
      link.download = `${conversation.title || '聊天记录'}_${new Date().toISOString().split('T')[0]}.json`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      URL.revokeObjectURL(url);

      message.success('聊天记录导出成功');
    } catch (error) {
      console.error('导出失败:', error);
      message.error('导出失败，请重试');
    }
  };

  const onAddConversation = (item: FunctionMenuItem) => {
    const newConversation = createConversation(item.key as MenuPage, []);
    if (newConversation) {
      chooseActiveConversation(newConversation.id);
      navigate(`/${item.key}/${newConversation.id}`);
    }
  };

  const onConversationClick = (conversationId: string) => {
    try {
      if (editingConversationId && editingConversationId !== conversationId) {
        setEditingConversationId(null);
      }

      const conversation = conversations.find(
        (conv) => conv.id === conversationId
      );

      if (conversation) {
        // 先清除activeConversation，强制触发重新渲染
        if (activeConversation?.id !== conversationId) {
          clearActiveConversation();
        }

        chooseActiveMenuPage(conversation.type);
        chooseActiveConversation(conversationId);
        navigate(`/${conversation.type}/${conversationId}`);
      }
    } catch (error) {
      console.error("处理会话点击出错:", error);
    }
  };



  // 编辑会话标题
  const startEditingTitle = (
    conversation: Conversation,
    e: React.MouseEvent
  ) => {
    e.stopPropagation();
    setEditingConversationId(conversation.id);
    setEditingTitle(conversation.title);
    // 等待 DOM 更新后聚焦输入框
    setTimeout(() => {
      if (inputRef.current) {
        inputRef.current.focus();
        inputRef.current.select();
      }
    }, 50);
  };

  const saveTitle = (conversationId: string, e?: React.MouseEvent) => {
    if (e) e.stopPropagation();
    if (editingTitle.trim()) {
      updateConversationTitle(conversationId, editingTitle.trim());
    }
    setEditingConversationId(null);
  };

  const cancelEditing = (e?: React.MouseEvent) => {
    if (e) e.stopPropagation();
    setEditingConversationId(null);
  };

  // 处理输入框按键事件
  const handleKeyDown = (conversationId: string, e: React.KeyboardEvent) => {
    e.stopPropagation();
    if (e.key === "Enter") {
      saveTitle(conversationId);
    } else if (e.key === "Escape") {
      cancelEditing();
    }
  };

  // 创建下拉菜单配置
  const getDropdownMenu = (conversation: any): MenuProps => ({
    items: [
      {
        key: 'rename',
        label: '重命名',
        icon: <EditOutlined />,
        onClick: (e) => {
          e.domEvent.stopPropagation();
          startEditingTitle(conversation, e.domEvent as any);
        }
      },
      {
        key: 'export',
        label: '导出',
        icon: <DownloadOutlined />,
        onClick: (e) => {
          e.domEvent.stopPropagation();
          exportConversation(conversation);
        }
      },
      {
        type: 'divider'
      },
      {
        key: 'delete',
        label: '删除',
        icon: <DeleteOutlined />,
        danger: true,
        onClick: (e) => {
          e.domEvent.stopPropagation();
          if (conversations.length <= 1) {
            message.info("至少需要保留一个会话");
            return;
          }

          if (activeConversation?.id === conversation.id) {
            const type = activeConversation.type;
            navigate(`/${type}`);
            setTimeout(
              () => deleteConversation(conversation.id),
              100
            );
          } else {
            deleteConversation(conversation.id);
          }
        }
      }
    ]
  });

  return (
    <>
      <div
        className={`${menuCollapsed ? styles.menuCollapsed : styles.menu}`}
        onClick={menuCollapsed ? toggleMenuCollapsed : undefined}
      >
        {menuCollapsed ? (
          // 🌟 折叠状态内容
          <>
            <div className={styles.collapsedHeader}>
              <div className={styles.collapsedLogoContainer}>
                <Image
                  src="/logo.png"
                  preview={false}
                  className={styles.collapsedLogo}
                />
                <div className={styles.expandHint}>
                  <span className={styles.expandText}>打开边栏</span>
                </div>
              </div>
            </div>

            <Tooltip title="新聊天" placement="right">
              <div
                className={styles.collapsedNewChatButton}
                onClick={(e) => {
                  e.stopPropagation();
                  handleNewChat();
                }}
              >
                <PlusOutlined />
              </div>
            </Tooltip>

            <Tooltip title="搜索聊天 (⌘K)" placement="right">
              <div
                className={styles.collapsedSearchButton}
                onClick={(e) => {
                  e.stopPropagation();
                  handleSearchModalOpen();
                }}
              >
                <SearchOutlined />
              </div>
            </Tooltip>

            <div className={styles.collapsedFunctionMenu}>
              {functionMenuItems.filter(item => item.key !== 'chat').map((item) => (
                <Tooltip key={item.key} title={item.label} placement="right">
                  <div
                    className={styles.collapsedFunctionItem}
                    onClick={(e) => {
                      e.stopPropagation();
                      clearActiveConversation();
                      navigate(`/${item.key}`);
                    }}
                  >
                    {item.icon}
                  </div>
                </Tooltip>
              ))}
            </div>
          </>
        ) : (
          // 🌟 展开状态内容
          <>
            {/* 🌟 顶部信息 */}
            <div className={styles.userProfile}>
              <Space
                align="center"
                className={styles.logoContainer}
                onClick={() => {
                  clearActiveConversation();
                  navigate('/');
                }}
              >
                <Image src="/logo.png" preview={false} style={{ width: 34, height: 34 }} />
                <Typography.Title level={4} style={{ margin: 0, fontSize: 18 }}>
                  JCode AI Hub
                </Typography.Title>
              </Space>
              <Button
                type="text"
                icon={<MenuFoldOutlined />}
                onClick={toggleMenuCollapsed}
                className={styles.collapseButton}
              />
            </div>

            {/* 🌟 新聊天按钮 */}
            <div className={styles.newChatContainer}>
              <Button
                type="text"
                icon={<PlusOutlined />}
                onClick={handleNewChat}
                className={styles.newChatButton}
                block
              >
                新聊天
              </Button>
            </div>

            {/* 🌟 搜索框 */}
            <div className={styles.searchContainer}>
              <Input
                ref={searchInputRef}
                placeholder="搜索聊天"
                prefix={<SearchOutlined />}
                value=""
                readOnly
                onClick={handleSearchModalOpen}
                className={styles.searchInput}
                suffix={
                  <Typography.Text className={styles.shortcutHint}>
                    {navigator.platform.toLowerCase().includes('mac') ? '⌘K' : 'Ctrl+K'}
                  </Typography.Text>
                }
              />
            </div>

            {/* 🌟 功能菜单 */}
            <div className={styles.functionMenu}>
              {functionMenuItems.filter(item => item.key !== 'chat').map((item) => {
                return (
                  <div
                    key={item.key}
                    className={styles.functionMenuItem}
                    onClick={() => {
                      clearActiveConversation();
                      navigate(`/${item.key}`);
                    }}
                  >
                    <Space>
                      {item.icon}
                      <span>{item.label}</span>
                    </Space>
                  </div>
                );
              })}
            </div>

            {/* 🌟 对话历史 */}
            <div className={styles.conversationsContainer}>
              <Typography.Text className={styles.menuTitle}>
                对话历史
              </Typography.Text>
              <div className={styles.conversationsScrollContainer}>
                {filteredConversations.length === 0 && searchQuery ? (
                  <div className={styles.noResults}>
                    <Typography.Text type="secondary">
                      未找到匹配的聊天记录
                    </Typography.Text>
                  </div>
                ) : (
                  filteredConversations.map((conversation) => (
              <div
                key={conversation.id}
                className={`${styles.conversationItem} ${
                  activeConversation?.id === conversation.id ? "active" : ""
                }`}
                onClick={() => onConversationClick(conversation.id)}
              >
                {/* 编辑模式 */}
                {editingConversationId === conversation.id ? (
                  <div
                    className={styles.titleEditContainer}
                    onClick={(e) => e.stopPropagation()}
                  >
                    <Input
                      ref={inputRef}
                      value={editingTitle}
                      onChange={(e) => setEditingTitle(e.target.value)}
                      onKeyDown={(e) => handleKeyDown(conversation.id, e)}
                      className={styles.titleInput}
                      size="small"
                    />
                    <Button
                      type="text"
                      size="small"
                      icon={<CheckOutlined />}
                      className={styles.titleEditButton}
                      onClick={(e) => saveTitle(conversation.id, e)}
                    />
                    <Button
                      type="text"
                      size="small"
                      icon={<CloseOutlined />}
                      className={styles.titleEditButton}
                      onClick={cancelEditing}
                    />
                  </div>
                ) : (
                  <>
                    <span className={styles.conversationTitle}>
                      {conversation.title}
                    </span>
                    <div
                      className={`${styles.actionButtonsContainer} actionButtonsContainer`}
                      onClick={(e) => e.stopPropagation()}
                    >
                      <Dropdown
                        menu={getDropdownMenu(conversation)}
                        trigger={['click']}
                        placement="bottomRight"
                        overlayClassName={styles.conversationDropdown}
                        getPopupContainer={() => document.body}
                        align={{
                          offset: [0, 4]
                        }}
                      >
                        <Button
                          type="text"
                          className={styles.moreButton}
                          icon={<MoreOutlined />}
                          onClick={(e) => e.stopPropagation()}
                        />
                      </Dropdown>
                    </div>
                  </>
                )}
              </div>
                  ))
                )}
              </div>
            </div>

            {/* 🌟 底部链接 */}
            <Space className={styles.bottomLinkWrapper}>
              <Tooltip title={"问题反馈"}>
                <a
                  href="https://github.com/JCodeNest/spring-ai-hub/issues"
                  target="_blank"
                  rel="noopener noreferrer"
                >
                  <Button icon={<FormOutlined />} />
                </a>
              </Tooltip>
              {/* <Tooltip title={"钉钉群"}>
                <Button
                  icon={<DingdingOutlined />}
                  onClick={() => setIsDingTalkModalOpen(true)}
                />
              </Tooltip> */}

              <Tooltip title={"微信群"}>
                <Button
                  icon={<WechatWorkOutlined />}
                  onClick={() => setIsWeChatModalOpen(true)}
                />
              </Tooltip>
            </Space>
          </>
        )}

        <Modal
          title="钉钉群"
          open={isDingTalkModalOpen}
          onCancel={() => setIsDingTalkModalOpen(false)}
          onOk={() => setIsDingTalkModalOpen(false)}
          centered
        >
          <img
            src="/dingtalk.png"
            alt="钉钉群"
            style={{
              width: "100%",
              margin: "0 auto",
            }}
          />
        </Modal>

        <Modal
          title="微信群"
          open={isWeChatModalOpen}
          onCancel={() => setIsWeChatModalOpen(false)}
          onOk={() => setIsWeChatModalOpen(false)}
          centered
        >
          <img
            src="/wechat.png"
            alt="微信群"
            style={{
              width: "100%",
              textAlign: "center",
              margin: "0 auto",
            }}
          />
        </Modal>

        {/* 🌟 搜索弹窗 */}
        <Modal
          title={null}
          open={isSearchModalOpen}
          onCancel={() => {
            setIsSearchModalOpen(false);
            setSearchQuery("");
          }}
          footer={null}
          centered
          width={600}
          className={styles.searchModal}
          destroyOnClose
        >
          <div className={styles.searchModalContent}>
            <div className={styles.searchModalHeader}>
              <Input
                ref={modalSearchInputRef}
                placeholder="搜索聊天"
                prefix={<SearchOutlined />}
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className={styles.searchModalInput}
                size="large"
                autoFocus
              />
            </div>

            <div className={styles.searchResults}>
              {searchQuery ? (
                filteredConversations.length > 0 ? (
                  <>
                    <div className={styles.searchResultsHeader}>
                      <Typography.Text type="secondary">
                        找到 {filteredConversations.length} 个聊天记录
                      </Typography.Text>
                    </div>
                    {filteredConversations.map((conversation) => (
                      <div
                        key={conversation.id}
                        className={styles.searchResultItem}
                        onClick={() => handleSearchConversationSelect(conversation)}
                      >
                        <div className={styles.searchResultTitle}>
                          {conversation.title}
                        </div>
                        <div className={styles.searchResultMeta}>
                          {new Date(conversation.createdAt).toLocaleDateString()}
                        </div>
                      </div>
                    ))}
                  </>
                ) : (
                  <div className={styles.searchNoResults}>
                    <Typography.Text type="secondary">
                      未找到匹配的聊天记录
                    </Typography.Text>
                  </div>
                )
              ) : (
                <div className={styles.searchPlaceholder}>
                  <Typography.Text type="secondary">
                    输入关键词搜索聊天记录
                  </Typography.Text>
                </div>
              )}
            </div>
          </div>
        </Modal>
      </div>
    </>
  );
};

export default FunctionMenu;
