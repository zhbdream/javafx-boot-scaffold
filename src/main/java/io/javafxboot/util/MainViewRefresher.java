package io.javafxboot.util;

import io.javafxboot.ctrl.MainCtrl;
import io.javafxboot.config.UserContext;
import io.javafxboot.entity.User;
import io.javafxboot.service.UserService;
import javafx.application.Platform;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 主界面 UI 刷新（权限/用户信息变更后即时生效）
 */
@Slf4j
@Component
public class MainViewRefresher {

    @Autowired
    private MainCtrl mainCtrl;

    @Autowired
    private UserContext userContext;

    @Autowired
    private UserService userService;

    public void refresh() {
        Platform.runLater(() -> {
            try {
                mainCtrl.refreshUi();
            } catch (Exception e) {
                log.debug("主界面刷新跳过: {}", e.getMessage());
            }
        });
    }

    public void refreshIfCurrentUserAffected(Long userId) {
        User current = userContext.getCurrentUser();
        if (current != null && userId != null && userId.equals(current.getId())) {
            refresh();
        }
    }

    public void refreshIfCurrentUserHasRole(Long roleId) {
        User current = userContext.getCurrentUser();
        if (current == null || roleId == null) {
            return;
        }
        List<Long> roleIds = userService.getUserRoleIds(current.getId());
        if (roleIds != null && roleIds.contains(roleId)) {
            refresh();
        }
    }
}
