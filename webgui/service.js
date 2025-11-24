/**
 * 登录/注册业务逻辑服务
 * 职责：表单验证、API请求、数据处理（不直接操作DOM）
 */
const AuthService = (function() {
    // 配置信息（可根据环境切换，统一管理接口路径）
    const config = {
        baseApi: 'http://localhost:9002/user', // 接口基础路径，减少重复编写
        loginApi: '/users/login',              // 登录接口相对路径
        registerApi: '/users/register',        // 注册接口相对路径
        aiChatPage: 'chat.html',               // 登录成功跳转页面
        requestTimeout: 8000,                  // 请求超时时间（毫秒）
        credentials: 'include'                 // 跨域携带Cookie（根据后端需求调整）
    };

    /**
     * 私有工具方法：防抖函数（防止频繁触发验证）
     * @param {Function} func - 执行函数
     * @param {number} wait - 等待时间（默认300ms）
     * @returns {Function} 防抖后的函数
     */
    function debounce(func, wait = 300) {
        let timeout = null;
        return function(...args) {
            const context = this;
            clearTimeout(timeout);
            timeout = setTimeout(() => func.apply(context, args), wait);
        };
    }

    /**
     * 私有工具方法：拼接完整接口地址（处理路径拼接错误）
     * @param {string} relativeUrl - 接口相对路径
     * @returns {string} 完整接口地址
     */
    function getFullApiUrl(relativeUrl) {
        // 去除baseApi结尾和relativeUrl开头的斜杠，避免重复拼接（如"xxx/" + "/xxx" → "xxx/xxx"）
        return config.baseApi.replace(/\/$/, '') + '/' + relativeUrl.replace(/^\//, '');
    }

    /**
     * 私有工具方法：检查请求数据是否为空（避免发送空请求体）
     * @param {Object} data - 请求数据
     * @returns {boolean} 是否为空（无有效字段）
     */
    function isEmptyData(data) {
        if (!data || typeof data !== 'object') return true;
        // 检查所有字段是否为 null/undefined/空字符串（忽略空对象/数组）
        return Object.values(data).every(val => 
            val === null || val === undefined || (typeof val === 'string' && val.trim() === '')
        );
    }

    /**
     * 私有工具方法：密码强度检测（辅助提示，非强制验证）
     * @param {string} password - 密码
     * @returns {string} 强度等级（weak/medium/strong）
     */
    function getPasswordStrength(password) {
        const trimmedPwd = password.trim();
        let strength = 0;
        // 长度达标（8位以上）
        if (trimmedPwd.length >= 8) strength += 1;
        // 包含小写字母
        if (/[a-z]/.test(trimmedPwd)) strength += 1;
        // 包含大写字母
        if (/[A-Z]/.test(trimmedPwd)) strength += 1;
        // 包含数字
        if (/[0-9]/.test(trimmedPwd)) strength += 1;
        // 包含特殊符号
        if (/[!@#$%^&*]/.test(trimmedPwd)) strength += 1;

        if (strength >= 4) return 'strong';
        if (strength >= 3) return 'medium';
        return 'weak';
    }

    /**
     * 私有工具方法：发送HTTP请求（核心优化：完善错误处理、请求体检查）
     * @param {string} relativeUrl - 接口相对路径
     * @param {Object} data - 请求数据
     * @returns {Promise<Object>} 后端返回的完整JSON结果
     */
    async function sendRequest(relativeUrl, data) {
        const fullUrl = getFullApiUrl(relativeUrl);

        // 1. 提前检查请求数据是否为空（避免发送空请求体导致后端报错）
        if (isEmptyData(data)) {
            throw new Error('请求数据不能为空，请填写必要的表单字段');
        }

        // 2. 创建超时Promise（防止请求长时间无响应）
        const timeoutPromise = new Promise((_, reject) => {
            setTimeout(() => {
                reject(new Error(`请求超时（${config.requestTimeout}ms），请检查：1.网络连接 2.后端服务是否启动`));
            }, config.requestTimeout);
        });

        try {
            // 3. 发送POST请求（显式配置跨域、Content-Type等关键参数）
            const response = await Promise.race([
                fetch(fullUrl, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json', // 明确编码，避免中文乱码
                        'Accept': 'application/json' // 告诉后端期望返回JSON格式
                    },
                    body: JSON.stringify(data), // 强制转换为JSON字符串（修复"请求体缺失"问题）
                    credentials: config.credentials, // 跨域携带Cookie（如需登录状态保持）
                    mode: 'cors' // 显式指定跨域模式（增强浏览器兼容性）
                }),
                timeoutPromise
            ]);

            // 4. 解析响应数据（无论状态码是否200，先尝试解析JSON）
            let responseData;
            try {
                responseData = await response.json();
            } catch (parseError) {
                // 后端返回非JSON格式（如500错误页面）
                throw new Error(`后端返回数据格式错误，无法解析（状态码：${response.status}）`);
            }

            // 5. 处理HTTP错误状态码（4xx/5xx）
            if (!response.ok) {
                // 优先使用后端返回的错误信息，否则使用HTTP状态描述
                const errorMsg = responseData?.message || 
                                `请求失败（状态码：${response.status}）：${response.statusText}`;
                throw new Error(errorMsg);
            }

            // 6. 返回完整响应数据（包含code/message/data字段）
            return responseData;
        } catch (requestError) {
            // 7. 统一包装错误信息（区分网络错误、跨域错误等场景）
            if (requestError.message.includes('Failed to fetch')) {
                throw new Error('无法连接到服务器，请检查：1.后端服务是否启动 2.跨域配置是否正确 3.接口地址是否错误');
            }
            throw requestError; // 其他错误直接抛出，由UI层处理
        }
    }

    // ------------------------------ 登录相关业务 ------------------------------
    /**
     * 登录表单验证（手机号）
     * @param {string} phone - 手机号
     * @returns {Object} { valid: boolean, message: string }
     */
    function validateLoginPhone(phone) {
        const trimmedPhone = (phone || '').trim();
        if (!trimmedPhone) {
            return { valid: false, message: '请输入手机号码' };
        }
        if (!/^1[3-9]\d{9}$/.test(trimmedPhone)) {
            return { valid: false, message: '请输入正确的11位手机号码（如13800138000）' };
        }
        return { valid: true, message: '' };
    }

    /**
     * 登录表单验证（密码）
     * @param {string} password - 密码
     * @returns {Object} { valid: boolean, message: string }
     */
    function validateLoginPassword(password) {
        const trimmedPwd = (password || '').trim();
        if (!trimmedPwd) {
            return { valid: false, message: '请输入密码' };
        }
        if (trimmedPwd.length < 6 || trimmedPwd.length > 20) {
            return { valid: false, message: '密码长度需为6-20位' };
        }
        // 密码强度提示（非错误，仅辅助用户）
        const strength = getPasswordStrength(trimmedPwd);
        const strengthMsg = strength === 'weak' ? '（密码强度较弱，建议包含字母、数字和特殊符号）' : '';
        return { valid: true, message: strengthMsg };
    }

    /**
     * 登录表单整体验证（整合所有字段验证）
     * @param {Object} formData - 登录表单数据 { phone, password }
     * @returns {Object} { valid: boolean, errors: Object, tips: Object }
     */
    function validateLoginForm(formData) {
        const errors = {}; // 错误信息（阻止提交）
        const tips = {};   // 提示信息（不阻止提交，如密码强度）
        let isValid = true;

        // 验证手机号
        const phoneResult = validateLoginPhone(formData.phone);
        if (!phoneResult.valid) {
            errors.phone = phoneResult.message;
            isValid = false;
        }

        // 验证密码（同时处理强度提示）
        const pwdResult = validateLoginPassword(formData.password);
        if (!pwdResult.valid) {
            errors.password = pwdResult.message;
            isValid = false;
        } else if (pwdResult.message) {
            tips.password = pwdResult.message;
        }

        return { valid: isValid, errors: errors, tips: tips };
    }

    /**
     * 提交登录请求（优化：明确返回结构、增加调试日志）
     * @param {Object} formData - 登录表单数据 { phone, password }
     * @returns {Promise<Object>} 登录结果 { success: boolean, redirectUrl: string, userInfo: Object, token: string }
     */
    async function submitLogin(formData) {
        // 1. 前端表单验证（失败直接抛出错误）
        const validateResult = validateLoginForm(formData);
        if (!validateResult.valid) {
            const error = new Error('表单验证失败，请检查输入内容');
            error.cause = { errors: validateResult.errors, tips: validateResult.tips };
            throw error;
        }

        // 2. 构造请求数据（确保字段非空，避免空字符串）
        const requestData = {
            phone: (formData.phone || '').trim(),
            password: (formData.password || '').trim()
        };

        // 3. 发送登录请求（打印日志，便于排查问题）
        console.log('[登录请求] 接口地址：', getFullApiUrl(config.loginApi));
        console.log('[登录请求] 提交数据：', requestData);
        const responseData = await sendRequest(config.loginApi, requestData);

        // 4. 处理后端返回结果（严格检查必要字段）
        if (responseData.code !== 200) {
            throw new Error(responseData.message || '登录失败，请稍后重试');
        }
        // 检查后端返回数据是否完整（避免token/user缺失）
        if (!responseData.data || !responseData.data.token || !responseData.data.user) {
            throw new Error('登录成功，但后端返回数据不完整（缺少token或用户信息）');
        }

        // 5. 存储登录状态（只存储必要信息，避免冗余数据）
        const userInfo = {
            id: responseData.data.user.id,
            phone: responseData.data.user.phone,
            username: responseData.data.user.username,
            role: responseData.data.user.role || 'USER' // 默认普通用户
        };
        localStorage.setItem('token', responseData.data.token);
        localStorage.setItem('userInfo', JSON.stringify(userInfo));
        localStorage.setItem('loginTime', Date.now().toString()); // 记录登录时间（用于过期判断）
        console.log('[登录成功] 存储用户信息：', userInfo);

        // 6. 返回标准化结果（便于UI层统一处理）
        return {
            success: true,
            redirectUrl: config.aiChatPage,
            userInfo: userInfo,
            token: responseData.data.token
        };
    }

    // ------------------------------ 注册相关业务 ------------------------------
    /**
     * 注册表单验证（手机号）
     * @param {string} phone - 手机号
     * @returns {Object} { valid: boolean, message: string }
     */
    function validateRegPhone(phone) {
        const trimmedPhone = (phone || '').trim();
        if (!trimmedPhone) {
            return { valid: false, message: '请输入手机号码' };
        }
        if (!/^1[3-9]\d{9}$/.test(trimmedPhone)) {
            return { valid: false, message: '请输入正确的11位手机号码（如13800138000）' };
        }
        return { valid: true, message: '' };
    }

    /**
     * 注册表单验证（用户名）
     * @param {string} username - 用户名
     * @returns {Object} { valid: boolean, message: string }
     */
    function validateRegUsername(username) {
        const trimmedName = (username || '').trim();
        if (!trimmedName) {
            return { valid: false, message: '请输入用户名' };
        }
        if (trimmedName.length < 2 || trimmedName.length > 50) {
            return { valid: false, message: '用户名长度需为2-50位' };
        }
        if (!/^[\u4e00-\u9fa5a-zA-Z0-9_]+$/.test(trimmedName)) {
            return { valid: false, message: '用户名只能包含中文、字母、数字和下划线' };
        }
        return { valid: true, message: '' };
    }

    /**
     * 注册表单验证（密码）
     * @param {string} password - 密码
     * @returns {Object} { valid: boolean, message: string, strength: string }
     */
    function validateRegPassword(password) {
        const trimmedPwd = (password || '').trim();
        if (!trimmedPwd) {
            return { valid: false, message: '请设置密码', strength: 'none' };
        }
        if (trimmedPwd.length < 8 || trimmedPwd.length > 20) {
            return { valid: false, message: '密码长度需为8-20位', strength: 'none' };
        }
        if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*])/.test(trimmedPwd)) {
            return { valid: false, message: '密码需包含大小写字母、数字和特殊符号（!@#$%^&*）', strength: 'none' };
        }
        // 返回密码强度（用于UI层显示强度提示）
        const strength = getPasswordStrength(trimmedPwd);
        const strengthMsg = strength === 'strong' ? '（密码强度：强）' : 
                           strength === 'medium' ? '（密码强度：中）' : '（密码强度：弱）';
        return { valid: true, message: strengthMsg, strength: strength };
    }

    /**
     * 注册表单验证（确认密码）
     * @param {string} password - 密码
     * @param {string} confirmPassword - 确认密码
     * @returns {Object} { valid: boolean, message: string }
     */
    function validateRegPasswordConfirm(password, confirmPassword) {
        const trimmedPwd = (password || '').trim();
        const trimmedConfirm = (confirmPassword || '').trim();
        
        if (!trimmedConfirm) {
            return { valid: false, message: '请确认密码' };
        }
        if (trimmedConfirm !== trimmedPwd) {
            return { valid: false, message: '两次输入的密码不一致' };
        }
        return { valid: true, message: '' };
    }

    /**
     * 注册表单验证（邮箱，选填）
     * @param {string} email - 邮箱
     * @returns {Object} { valid: boolean, message: string }
     */
    function validateRegEmail(email) {
        const trimmedEmail = (email || '').trim();
        // 邮箱为空时不验证（选填字段）
        if (!trimmedEmail) {
            return { valid: true, message: '' };
        }
        // 邮箱格式验证（标准邮箱正则）
        const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
        if (!emailRegex.test(trimmedEmail)) {
            return { valid: false, message: '请输入正确的邮箱格式（如xxx@xxx.com）' };
        }
        return { valid: true, message: '' };
    }

    /**
     * 注册表单整体验证（整合所有字段验证）
     * @param {Object} formData - 注册表单数据 { phone, username, password, confirmPassword, email }
     * @returns {Object} { valid: boolean, errors: Object, tips: Object }
     */
    function validateRegisterForm(formData) {
        const errors = {}; // 错误信息（阻止提交）
        const tips = {};   // 提示信息（如密码强度）
        let isValid = true;

        // 验证手机号
        const phoneResult = validateRegPhone(formData.phone);
        if (!phoneResult.valid) {
            errors.phone = phoneResult.message;
            isValid = false;
        }

        // 验证用户名
        const usernameResult = validateRegUsername(formData.username);
        if (!usernameResult.valid) {
            errors.username = usernameResult.message;
            isValid = false;
        }

        // 验证密码（同时处理强度提示）
        const pwdResult = validateRegPassword(formData.password);
        if (!pwdResult.valid) {
            errors.password = pwdResult.message;
            isValid = false;
        } else {
            tips.passwordStrength = pwdResult.message;
            tips.passwordStrengthLevel = pwdResult.strength;
        }

        // 验证确认密码
        const confirmPwdResult = validateRegPasswordConfirm(formData.password, formData.confirmPassword);
        if (!confirmPwdResult.valid) {
            errors.confirmPassword = confirmPwdResult.message;
            isValid = false;
        }

        // 验证邮箱（选填）
        const emailResult = validateRegEmail(formData.email);
        if (!emailResult.valid) {
            errors.email = emailResult.message;
            isValid = false;
        }

        return { valid: isValid, errors: errors, tips: tips };
    }

    /**
     * 提交注册请求（优化：明确返回结构、处理后端常见错误）
     * @param {Object} formData - 注册表单数据 { phone, username, password, confirmPassword, email }
     * @returns {Promise<Object>} 注册结果 { success: boolean, phone: string }
     */
    async function submitRegister(formData) {
        // 1. 前端表单验证（失败直接抛出错误）
        const validateResult = validateRegisterForm(formData);
        if (!validateResult.valid) {
            const error = new Error('表单验证失败，请检查输入内容');
            error.cause = { errors: validateResult.errors, tips: validateResult.tips };
            throw error;
        }

        // 2. 构造请求数据（处理选填字段，避免传递空字符串）
        const requestData = {
            phone: (formData.phone || '').trim(),
            username: (formData.username || '').trim(),
            password: (formData.password || '').trim(),
            confirmPassword: (formData.confirmPassword || '').trim(),
            email: (formData.email || '').trim() || null // 邮箱为空时传递null，避免后端解析错误
        };

        // 3. 发送注册请求（打印日志，便于排查）
        console.log('[注册请求] 接口地址：', getFullApiUrl(config.registerApi));
        console.log('[注册请求] 提交数据：', requestData);
        const responseData = await sendRequest(config.registerApi, requestData);

        // 4. 处理后端返回结果
        if (responseData.code !== 200) {
            // 针对常见业务错误（如手机号已注册、用户名已存在）单独提示
            const errorMsg = responseData.message || '注册失败，请稍后重试';
            throw new Error(errorMsg);
        }

        // 5. 返回标准化结果（携带注册手机号，用于UI层自动填充登录表单）
        return {
            success: true,
            phone: requestData.phone // 返回注册手机号
        };
    }

    // ------------------------------ 暴露公共方法（供UI层调用） ------------------------------
    return {
        // 登录相关（防抖处理验证方法，避免频繁触发）
        validateLoginPhone: debounce(validateLoginPhone),
        validateLoginPassword: debounce(validateLoginPassword),
        validateLoginForm: validateLoginForm,
        submitLogin: submitLogin,

        // 注册相关（防抖处理验证方法）
        validateRegPhone: debounce(validateRegPhone),
        validateRegUsername: debounce(validateRegUsername),
        validateRegPassword: debounce(validateRegPassword),
        validateRegPasswordConfirm: debounce(validateRegPasswordConfirm),
        validateRegEmail: debounce(validateRegEmail),
        validateRegisterForm: validateRegisterForm,
        submitRegister: submitRegister,

        // 配置信息（只读，返回拷贝避免外部修改原配置）
        getConfig: () => ({ ...config }),

        // 辅助方法：清除本地登录状态（如退出登录）
        clearLoginState: () => {
            localStorage.removeItem('token');
            localStorage.removeItem('userInfo');
            localStorage.removeItem('loginTime');
            console.log('[清除登录状态] 本地存储已清空');
        },

        // 辅助方法：获取当前登录状态
        getCurrentLoginState: () => {
            const token = localStorage.getItem('token');
            const userInfoStr = localStorage.getItem('userInfo');
            const loginTime = localStorage.getItem('loginTime');
            
            if (!token || !userInfoStr || !loginTime) {
                return { isLoggedIn: false, userInfo: null, token: null };
            }

            // 简单判断登录是否过期（假设7天过期）
            const sevenDays = 7 * 24 * 60 * 60 * 1000;
            const isExpired = Date.now() - Number(loginTime) > sevenDays;
            if (isExpired) {
                AuthService.clearLoginState(); // 过期自动清除状态
                return { isLoggedIn: false, userInfo: null, token: null };
            }

            return {
                isLoggedIn: true,
                userInfo: JSON.parse(userInfoStr),
                token: token
            };
        }
    };
})();