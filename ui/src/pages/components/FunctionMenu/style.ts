import { createStyles } from "antd-style";

export const useStyle = createStyles(({ token, css }) => {
  return {
    menuCollapsed: css`
      width: 60px;
      min-width: 60px;
      padding: 12px 8px;
      background: ${token.colorBgLayout}80;
      height: 100%;
      display: flex;
      flex-direction: column;
      box-sizing: border-box;
      overflow: visible;
      cursor: pointer;
      transition: width 0.3s ease-in-out;

      &:hover {
        background: ${token.colorBgTextHover}40;
      }
    `,
    menu: css`
      background: ${token.colorBgLayout}80;
      max-width: 260px;
      min-width: 0px;
      height: 100%;
      display: flex;
      flex-direction: column;
      padding: 0 12px;
      box-sizing: border-box;
      overflow-y: auto;
      overflow-x: hidden;
      transition: width 0.8s ease-in-out;

      border-right: 0.01rem solid ${token.colorBorder};
    `,
    userProfile: css`
      display: flex;
      height: 30px;
      width: 100%;
      justify-content: space-between;
      gap: 12px;
      align-items: center;
      padding: 16px 0;
      border-bottom: 1px solid ${token.colorBorderSecondary};
      margin-bottom: 16px;
      img {
        height: 121px;
      }
    `,
    logoContainer: css`
      cursor: pointer;
      border-radius: 8px;
      padding: 4px 8px;
      margin: -4px -8px;
      transition: background-color 0.2s ease;

      &:hover {
        background-color: ${token.colorBgTextHover};
      }

      &:active {
        background-color: ${token.colorBgTextActive};
      }
    `,
    collapseButton: css`
      &.ant-btn {
        color: ${token.colorTextTertiary};
        border: none;
        box-shadow: none;
        padding: 4px;

        &:hover {
          color: ${token.colorText};
          background-color: ${token.colorBgTextHover};
        }
      }
    `,
    newChatContainer: css`
      margin-bottom: 12px;
    `,
    newChatButton: css`
      &.ant-btn {
        height: 40px;
        border: 1px solid ${token.colorBorder};
        border-radius: 8px;
        color: ${token.colorText};
        background: transparent;
        display: flex;
        align-items: center;
        justify-content: flex-start;
        padding: 0 12px;

        &:hover {
          border-color: ${token.colorPrimaryHover};
          background-color: ${token.colorBgTextHover};
        }

        .anticon {
          font-size: 16px;
          margin-right: 8px;
        }
      }
    `,
    searchContainer: css`
      margin-bottom: 16px;
    `,
    searchInput: css`
      &.ant-input-affix-wrapper {
        border-radius: 8px;
        border: 1px solid ${token.colorBorder};
        background: ${token.colorBgContainer};
        cursor: pointer;
        transition: all 0.2s ease;

        &:hover {
          border-color: ${token.colorPrimaryHover};
          background: ${token.colorBgTextHover};
        }

        .ant-input {
          background: transparent;
          border: none;
          box-shadow: none;
          cursor: pointer;
          color: ${token.colorTextPlaceholder};

          &:focus {
            box-shadow: none;
          }
        }

        .ant-input-prefix {
          color: ${token.colorTextTertiary};
        }
      }
    `,
    shortcutHint: css`
      color: ${token.colorTextTertiary};
      font-size: 12px;
      background: ${token.colorBgTextHover};
      padding: 2px 6px;
      border-radius: 4px;
      border: 1px solid ${token.colorBorder};
    `,
    functionMenu: css`
      display: flex;
      flex-direction: column;
      width: 100%;
      gap: 4px;
      margin-bottom: 16px;
      padding: 0;
    `,
    functionMenuItem: css`
      padding: 10px 12px;
      cursor: pointer;
      border-radius: 8px;
      transition: background-color 0.2s ease;
      color: ${token.colorText};

      &:hover {
        background-color: ${token.colorBgTextHover};
      }

      .anticon {
        font-size: 16px;
        margin-right: 10px;
        color: ${token.colorTextSecondary};
      }

      span {
        font-size: 14px;
        font-weight: 500;
      }
    `,
    chooseModel: css`
      display: flex;
      flex-direction: column;
      color: rgba(0, 0, 0, 0.88);
      margin: 0 0 12px;
      gap: 8px;
    `,
    conversationsContainer: css`
      display: flex;
      flex-direction: column;
      gap: 8px;
      flex: 1;
      overflow: hidden;
      position: relative;
    `,
    conversationsScrollContainer: css`
      height: 100%;
      overflow: auto;
      padding-right: 2px;
      margin-bottom: 48px;
    `,
    conversationItem: css`
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 10px 12px;
      margin: 1px 0;
      cursor: pointer;
      border-radius: 8px;
      transition: background-color 0.2s ease;
      position: relative;

      &:hover {
        background-color: ${token.colorBgTextHover};

        .actionButtonsContainer {
          opacity: 1;
        }
      }

      &.active {
        background-color: ${token.colorBgTextHover};

        .actionButtonsContainer {
          opacity: 1;
        }
      }
    `,
    conversationTitle: css`
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      flex: 1;
      font-size: 14px;
      color: ${token.colorText};
      font-weight: 400;
      margin-right: 8px;
      min-width: 0;
    `,
    actionButtonsContainer: css`
      display: flex;
      align-items: center;
      opacity: 0;
      transition: opacity 0.2s ease;
      flex-shrink: 0;
    `,
    moreButton: css`
      &.ant-btn {
        width: 28px;
        height: 28px;
        padding: 0;
        border: none;
        background: transparent;
        color: ${token.colorTextTertiary};
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 6px;
        flex-shrink: 0;

        &:hover {
          background: ${token.colorBgTextHover};
          color: ${token.colorText};
        }

        &:focus {
          background: ${token.colorBgTextHover};
          color: ${token.colorText};
        }

        .anticon {
          font-size: 16px;
          transform: rotate(90deg);
        }
      }
    `,
    conversationDropdown: css`
      z-index: 1050;

      .ant-dropdown-menu {
        border-radius: 12px;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
        border: 1px solid ${token.colorBorderSecondary};
        padding: 8px;
        min-width: 180px;
        background: ${token.colorBgElevated};
        margin-top: 4px;

        .ant-dropdown-menu-item {
          border-radius: 8px;
          padding: 10px 12px;
          margin: 2px 0;
          font-size: 14px;
          line-height: 1.4;
          transition: all 0.2s ease;

          &:hover {
            background: ${token.colorBgTextHover};
          }

          .anticon {
            margin-right: 10px;
            font-size: 16px;
            width: 16px;
            display: inline-flex;
            align-items: center;
            justify-content: center;
          }
        }

        .ant-dropdown-menu-item-danger {
          color: ${token.colorError};

          &:hover {
            background: ${token.colorErrorBg};
            color: ${token.colorError};
          }

          .anticon {
            color: ${token.colorError};
          }
        }

        .ant-dropdown-menu-item-divider {
          margin: 6px 0;
          background: ${token.colorBorderSecondary};
          height: 1px;
        }
      }
    `,
    titleEditContainer: css`
      display: flex;
      align-items: center;
      width: 100%;
      gap: 6px;
      padding: 2px 0;
    `,
    titleInput: css`
      flex: 1;
      font-size: 14px;
      border-radius: 6px;

      &.ant-input {
        padding: 4px 8px;
        border: 1px solid ${token.colorPrimary};
        box-shadow: 0 0 0 2px ${token.colorPrimary}20;

        &:focus {
          border-color: ${token.colorPrimary};
          box-shadow: 0 0 0 2px ${token.colorPrimary}20;
        }
      }
    `,
    titleEditButton: css`
      padding: 0 6px;
      font-size: 12px;
      height: 24px;
      min-width: 24px;
      border-radius: 4px;

      &.ant-btn {
        display: flex;
        align-items: center;
        justify-content: center;

        &:hover {
          background: ${token.colorBgTextHover};
        }
      }
    `,

    bottomLinkWrapper: css`
      position: absolute;
      left: 20px;
      bottom: 8px;
      z-index: 10;
    `,
    menuTitle: css`
      color: ${token.colorTextTertiary};
      font-size: 14px;
    `,
    noResults: css`
      padding: 16px 12px;
      text-align: center;
      color: ${token.colorTextTertiary};
    `,
    collapsedHeader: css`
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 12px 0 16px;
      margin-bottom: 16px;
      position: relative;
    `,
    collapsedLogoContainer: css`
      position: relative;
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      border-radius: 8px;
      transition: all 0.2s ease;

      &:hover {
        > div:last-child {
          opacity: 1;
        }
      }
    `,
    collapsedLogo: css`
      width: 32px;
      height: 32px;
      transition: opacity 0.2s ease;
      opacity: 1;
    `,
    expandHint: css`
      position: absolute;
      top: 50%;
      left: 100%;
      transform: translate(8px, -50%);
      display: flex;
      align-items: center;
      justify-content: center;
      opacity: 0;
      transition: opacity 0.2s ease;
      background: rgba(0, 0, 0, 0.8);
      border-radius: 6px;
      padding: 6px 10px;
      white-space: nowrap;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
      z-index: 1000;
      pointer-events: none;
    `,
    expandIcon: css`
      font-size: 16px;
      color: white;
      display: flex;
      align-items: center;
      justify-content: center;
    `,
    expandText: css`
      font-size: 12px;
      color: white;
      line-height: 1;
    `,
    collapsedFunctionMenu: css`
      display: flex;
      flex-direction: column;
      gap: 8px;
      align-items: center;
      margin-bottom: 16px;
    `,
    collapsedFunctionItem: css`
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 8px;
      cursor: pointer;
      transition: background-color 0.2s ease;
      color: ${token.colorTextSecondary};

      &:hover {
        background-color: ${token.colorBgTextHover};
        color: ${token.colorText};
      }

      .anticon {
        font-size: 18px;
      }
    `,
    collapsedNewChatButton: css`
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 8px;
      border: 1px solid ${token.colorBorder};
      cursor: pointer;
      transition: all 0.2s ease;
      color: ${token.colorText};
      background: transparent;
      margin-bottom: 12px;

      &:hover {
        border-color: ${token.colorPrimaryHover};
        background-color: ${token.colorBgTextHover};
      }

      .anticon {
        font-size: 16px;
      }
    `,
    collapsedSearchButton: css`
      width: 40px;
      height: 32px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 6px;
      background: ${token.colorBgContainer};
      border: 1px solid ${token.colorBorder};
      cursor: pointer;
      transition: all 0.2s ease;
      color: ${token.colorTextTertiary};
      margin-bottom: 12px;

      &:hover {
        border-color: ${token.colorPrimaryHover};
        background-color: ${token.colorBgTextHover};
        color: ${token.colorText};
      }

      .anticon {
        font-size: 14px;
      }
    `,
    searchModal: css`
      .ant-modal-content {
        border-radius: 12px;
        overflow: hidden;
      }

      .ant-modal-body {
        padding: 0;
      }
    `,
    searchModalContent: css`
      display: flex;
      flex-direction: column;
      max-height: 60vh;
    `,
    searchModalHeader: css`
      padding: 20px 20px 16px;
      border-bottom: 1px solid ${token.colorBorderSecondary};
    `,
    searchModalInput: css`
      &.ant-input-affix-wrapper {
        border: none;
        box-shadow: none;
        background: ${token.colorBgContainer};
        font-size: 16px;

        &:focus-within {
          border: none;
          box-shadow: none;
        }

        .ant-input {
          font-size: 16px;
          background: transparent;

          &:focus {
            box-shadow: none;
          }
        }
      }
    `,
    searchResults: css`
      flex: 1;
      overflow-y: auto;
      max-height: 400px;
    `,
    searchResultsHeader: css`
      padding: 12px 20px 8px;
      border-bottom: 1px solid ${token.colorBorderSecondary};
    `,
    searchResultItem: css`
      padding: 12px 20px;
      cursor: pointer;
      border-radius: 8px;
      border-bottom: 1px solid ${token.colorBorderSecondary};
      transition: background-color 0.2s ease;

      &:hover {
        background-color: ${token.colorBgTextHover};
      }

      &:last-child {
        border-bottom: none;
      }
    `,
    searchResultTitle: css`
      font-size: 14px;
      font-weight: 500;
      color: ${token.colorText};
      margin-bottom: 4px;
    `,
    searchResultMeta: css`
      font-size: 12px;
      color: ${token.colorTextTertiary};
    `,
    searchNoResults: css`
      padding: 40px 20px;
      text-align: center;
    `,
    searchPlaceholder: css`
      padding: 40px 20px;
      text-align: center;
    `,
  };
});
