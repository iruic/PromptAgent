/**
 * 登录/注册UI交互脚本
 * 职责：DOM操作、事件绑定、视图更新（不包含核心业务逻辑）
 */
const AuthUI = (function() {
    // DOM元素缓存（仅在UI层维护）
    const elements = {
        // 选项卡
        tabBtns: document.querySelectorAll('.tab-btn'),
        forms: document.querySelectorAll('.form'),
        
        // 登录表单
        loginForm: document.getElementById('loginForm'),
        loginPhone: document.getElementById('loginPhone'),
        loginPwd: document.getElementById('loginPwd'),
        loginPhoneError: document.getElementById('loginPhoneError'),
        loginPwdError: document.getElementById('loginPwdError'),
        loginGlobalError: document.getElementById('loginGlobalError'),
        loginBtn: document.getElementById('loginBtn'),
        forgotPwdLink: document.getElementById('forgotPwdLink'),
        
        // 注册表单
        registerForm: document.getElementById('registerForm'),
        regPhone: document.getElementById('regPhone'),
        regUsername: document.getElementById('regUsername'),
        regPwd: document.getElementById('regPwd'),
        regPwdConfirm: document.getElementById('regPwdConfirm'),
        regEmail: document.getElementById('regEmail'),
        regPhoneError: document.getElementById('regPhoneError'),
        regUsernameError: document.getElementById('regUsernameError'),
        regPwdError: document.getElementById('regPwdError'),
        regPwdConfirmError: document.getElementById('regPwdConfirmError'),
        regEmailError: document.getElementById('regEmailError'),
        regGlobalError: document.getElementById('regGlobalError'),
        regBtn: document.getElementById('regBtn')
    };

    // ------------------------------ UI工具方法 ------------------------------
    /**
     * 显示错误提示
     * @param {HTMLElement} element - 错误提示元素
     * @param {string} text - 提示文本
     * @param {string} type - 类型（error/success）
     */
    function showMessage(element, text, type = 'error') {
        if (!element) return;
        element.innerHTML = `<i class="fas ${type === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'}"></i>${text}`;
        if (type === 'success') {
            element.classList.add('success-message');
        } else {
            element.classList.remove('success-message');
        }
    }

    /**
     * 清空错误提示
     * @param {HTMLElement} element - 错误提示元素
     */
    function clearMessage(element) {
        if (!element) return;
        element.textContent = '';
        element.classList.remove('success-message');
    }

    /**
     * 清空所有表单错误提示
     */
    function clearAllMessages() {
        // 登录表单
        clearMessage(elements.loginPhoneError);
        clearMessage(elements.loginPwdError);
        clearMessage(elements.loginGlobalError);
        
        // 注册表单
        clearMessage(elements.regPhoneError);
        clearMessage(elements.regUsernameError);
        clearMessage(elements.regPwdError);
        clearMessage(elements.regPwdConfirmError);
        clearMessage(elements.regEmailError);
        clearMessage(elements.regGlobalError);
    }

    /**
     * 设置按钮加载状态
     * @param {HTMLElement} btn - 按钮元素
     * @param {boolean} isLoading - 是否加载中
     */
    function setBtnLoading(btn, isLoading) {
        if (!btn) return;
        btn.disabled = isLoading;
        if (isLoading) {
            btn.innerHTML = '<span class="loading"></span> 处理中...';
        } else {
            // 恢复按钮原始文本
            if (btn.id === 'loginBtn') {
                btn.textContent = '登录';
            } else if (btn.id === 'regBtn') {
                btn.textContent = '注册';
            }
        }
    }

    // ------------------------------ 事件绑定 ------------------------------
    /**
     * 绑定选项卡切换事件
     */
    function bindTabSwitch() {
        elements.tabBtns.forEach(btn => {
            btn.addEventListener('click', () => {
                // 切换选项卡激活状态
                elements.tabBtns.forEach(b => b.classList.remove('active'));
                btn.classList.add('active');
                
                // 切换表单显示
                const targetTab = btn.dataset.tab;
                elements.forms.forEach(form => {
                    form.classList.remove('active');
                    if (form.id === `${targetTab}Form`) {
                        form.classList.add('active');
                    }
                });
                
                // 清空所有错误提示
                clearAllMessages();
            });
        });
    }

    /**
     * 绑定登录表单事件
     */
    function bindLoginForm() {
        // 实时验证：手机号
        elements.loginPhone.addEventListener('input', () => {
            const result = AuthService.validateLoginPhone(elements.loginPhone.value);
            if (!result.valid) {
                showMessage(elements.loginPhoneError, result.message);
            } else {
                clearMessage(elements.loginPhoneError);
            }
        });

        // 实时验证：密码
        elements.loginPwd.addEventListener('input', () => {
            const result = AuthService.validateLoginPassword(elements.loginPwd.value);
            if (!result.valid) {
                showMessage(elements.loginPwdError, result.message);
            } else {
                clearMessage(elements.loginPwdError);
            }
        });

        // 表单提交
        elements.loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            clearAllMessages();
            setBtnLoading(elements.loginBtn, true);

            try {
                // 调用业务层登录方法
                const loginResult = await AuthService.submitLogin({
                    phone: elements.loginPhone.value,
                    password: elements.loginPwd.value
                });

                // 登录成功：显示提示并跳转
                showMessage(elements.loginGlobalError, '登录成功，正在跳转...', 'success');
                setTimeout(() => {
                    window.location.href = loginResult.redirectUrl;
                }, 1000);

            } catch (error) {
                // 处理错误
                console.error('登录失败:', error);
                // 表单验证失败（有具体字段错误）
                if (error.cause && error.cause.errors) {
                    const errors = error.cause.errors;
                    if (errors.phone) showMessage(elements.loginPhoneError, errors.phone);
                    if (errors.password) showMessage(elements.loginPwdError, errors.password);
                } else {
                    // 其他错误（如API请求失败）
                    showMessage(elements.loginGlobalError, error.message);
                }
            } finally {
                // 恢复按钮状态
                setBtnLoading(elements.loginBtn, false);
            }
        });
    }

    /**
     * 绑定注册表单事件
     */
    function bindRegisterForm() {
        // 实时验证：手机号
        elements.regPhone.addEventListener('input', () => {
            const result = AuthService.validateRegPhone(elements.regPhone.value);
            if (!result.valid) {
                showMessage(elements.regPhoneError, result.message);
            } else {
                clearMessage(elements.regPhoneError);
            }
        });

        // 实时验证：用户名
        elements.regUsername.addEventListener('input', () => {
            const result = AuthService.validateRegUsername(elements.regUsername.value);
            if (!result.valid) {
                showMessage(elements.regUsernameError, result.message);
            } else {
                clearMessage(elements.regUsernameError);
            }
        });

        // 实时验证：密码
        elements.regPwd.addEventListener('input', () => {
            const pwdResult = AuthService.validateRegPassword(elements.regPwd.value);
            if (!pwdResult.valid) {
                showMessage(elements.regPwdError, pwdResult.message);
            } else {
                clearMessage(elements.regPwdError);
                // 密码变化时重新验证确认密码
                const confirmResult = AuthService.validateRegPasswordConfirm(
                    elements.regPwd.value, 
                    elements.regPwdConfirm.value
                );
                if (!confirmResult.valid) {
                    showMessage(elements.regPwdConfirmError, confirmResult.message);
                } else {
                    clearMessage(elements.regPwdConfirmError);
                }
            }
        });

        // 实时验证：确认密码
        elements.regPwdConfirm.addEventListener('input', () => {
            const result = AuthService.validateRegPasswordConfirm(
                elements.regPwd.value, 
                elements.regPwdConfirm.value
            );
            if (!result.valid) {
                showMessage(elements.regPwdConfirmError, result.message);
            } else {
                clearMessage(elements.regPwdConfirmError);
            }
        });

        // 实时验证：邮箱
        elements.regEmail.addEventListener('input', () => {
            const result = AuthService.validateRegEmail(elements.regEmail.value);
            if (!result.valid) {
                showMessage(elements.regEmailError, result.message);
            } else {
                clearMessage(elements.regEmailError);
            }
        });

        // 表单提交
        elements.registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            clearAllMessages();
            setBtnLoading(elements.regBtn, true);

            try {
                // 调用业务层注册方法
                const registerResult = await AuthService.submitRegister({
                    phone: elements.regPhone.value,
                    username: elements.regUsername.value,
                    password: elements.regPwd.value,
                    confirmPassword: elements.regPwdConfirm.value,
                    email: elements.regEmail.value
                });

                // 注册成功：显示提示并切换到登录表单
                showMessage(elements.regGlobalError, '注册成功，请登录', 'success');
                setTimeout(() => {
                    // 自动切换到登录表单
                    elements.tabBtns[0].click();
                    // 自动填充手机号并聚焦密码框
                    elements.loginPhone.value = registerResult.phone;
                    elements.loginPwd.focus();
                }, 1500);

            } catch (error) {
                // 处理错误
                console.error('注册失败:', error);
                // 表单验证失败（有具体字段错误）
                if (error.cause && error.cause.errors) {
                    const errors = error.cause.errors;
                    if (errors.phone) showMessage(elements.regPhoneError, errors.phone);
                    if (errors.username) showMessage(elements.regUsernameError, errors.username);
                    if (errors.password) showMessage(elements.regPwdError, errors.password);
                    if (errors.confirmPassword) showMessage(elements.regPwdConfirmError, errors.confirmPassword);
                    if (errors.email) showMessage(elements.regEmailError, errors.email);
                } else {
                    // 其他错误（如手机号已注册、API请求失败）
                    const errorMsg = error.message;
                    if (errorMsg.includes('手机号已注册')) {
                        showMessage(elements.regPhoneError, errorMsg);
                    } else if (errorMsg.includes('用户名已被使用')) {
                        showMessage(elements.regUsernameError, errorMsg);
                    } else {
                        showMessage(elements.regGlobalError, errorMsg);
                    }
                }
            } finally {
                // 恢复按钮状态
                setBtnLoading(elements.regBtn, false);
            }
        });
    }

    /**
     * 绑定其他辅助事件
     */
    function bindOtherEvents() {
        // 忘记密码链接
        elements.forgotPwdLink.addEventListener('click', (e) => {
            e.preventDefault();
            alert('密码重置功能即将上线，敬请期待！');
            // 实际项目中可跳转：window.location.href = 'forgot-password.html';
        });
    }

    /**
     * 初始化UI交互
     */
    function init() {
        bindTabSwitch();
        bindLoginForm();
        bindRegisterForm();
        bindOtherEvents();
        console.log('Auth UI 初始化完成');
    }

    // 暴露公共方法
    return {
        init: init
    };
})();

// 页面加载完成后初始化UI
document.addEventListener('DOMContentLoaded', AuthUI.init);