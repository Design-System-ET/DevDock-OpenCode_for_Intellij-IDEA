package com.design_system;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CustomShortcutSet;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.terminal.ui.TerminalWidget;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import com.intellij.ui.content.ContentManagerEvent;
import com.intellij.ui.content.ContentManagerListener;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.plugins.terminal.TerminalToolWindowManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OpenCodeToolWindowFactory implements ToolWindowFactory {

    private static final Logger LOG = Logger.getInstance(OpenCodeToolWindowFactory.class);
    private static final Map<String, TerminalWidget> terminalsByProject = new ConcurrentHashMap<>();

    @Override
    public void createToolWindowContent(Project project, ToolWindow toolWindow) {
        String projectPath = project.getBasePath();
        if (projectPath == null) {
            LOG.warn("Project base path is null, cannot initialize OpenCode terminal");
            return;
        }

        if (terminalsByProject.containsKey(projectPath)) {
            LOG.info("Terminal already exists for project: " + project.getName());
            return;
        }

        if (!isOpenCodeAvailable()) {
            showOpenCodeNotFoundNotification(toolWindow);
            return;
        }

        try {
            TerminalToolWindowManager manager = TerminalToolWindowManager.getInstance(project);

            TerminalWidget terminal = manager.createShellWidget(
                    projectPath,
                    "OpenCode",
                    true,
                    true
            );

            terminalsByProject.put(projectPath, terminal);

            JComponent component = terminal.getComponent();
            component.setFocusable(true);
            component.setRequestFocusEnabled(true);

            JPanel panel = new JPanel(new BorderLayout());
            panel.setFocusable(false);
            panel.add(component, BorderLayout.CENTER);

            Content content = ContentFactory.getInstance()
                    .createContent(panel, "by Design System", false);

            toolWindow.getContentManager().addContent(content);

            toolWindow.getContentManager().addContentManagerListener(new ContentManagerListener() {
                @Override
                public void selectionChanged(@NotNull ContentManagerEvent event) {
                    if (toolWindow.getContentManager().getSelectedContent() == content) {
                        component.requestFocusInWindow();
                    }
                }
            });

            AnAction escFallback = new AnAction() {
                @Override
                public void actionPerformed(@NotNull AnActionEvent e) {
                    component.requestFocusInWindow();
                }
            };
            escFallback.registerCustomShortcutSet(
                    new CustomShortcutSet(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0)),
                    component
            );

            component.requestFocusInWindow();
            terminal.sendCommandToExecute("opencode");
            LOG.info("OpenCode terminal initialized for project: " + project.getName());

        } catch (Exception e) {
            LOG.error("Failed to create OpenCode terminal", e);
        }
    }

    private boolean isOpenCodeAvailable() {
        try {
            List<String> command;
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                command = List.of("cmd", "/c", "opencode", "--version");
            } else {
                command = List.of("opencode", "--version");
            }
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            LOG.warn("OpenCode not found in PATH", e);
            return false;
        }
    }

    private void showOpenCodeNotFoundNotification(ToolWindow toolWindow) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("<html><body>OpenCode CLI not found.<br><br>" +
                "Please install OpenCode and ensure it's in your PATH.<br>" +
                "Visit: <a href='https://opencode.ai'>opencode.ai</a></body></html>");
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        panel.add(label, BorderLayout.CENTER);

        Content content = ContentFactory.getInstance().createContent(panel, "by Design System", false);
        toolWindow.getContentManager().addContent(content);
        LOG.warn("OpenCode not installed, showing notification");
    }
}