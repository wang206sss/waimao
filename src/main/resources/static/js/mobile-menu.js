(function() {
    'use strict';

    // 配置化管理 - 集中管理选择器和动画参数
    const config = {
        selectors: {
            mobileMenu: '#mobile-menu',
            toggleButton: '#mobile-menu-toggle, #search-toggle, #cart-toggle, #user-toggle',
            closeButton: '#close-mobile-menu',
            menuContent: '#mobile-menu > div',
            dropdownToggles: '.mobile-dropdown-toggle, #search-toggle, #cart-toggle, #user-toggle',
            navLinks: '.mobile-nav-link'
        },
        animation: {
            duration: 300,
            easing: 'ease-in-out'
        },
        debug: true
    };

    // 日志工具函数 - 支持调试模式开关
    const logger = {
        log: (...args) => config.debug && console.log('[MobileMenu]', ...args),
        error: (...args) => config.debug && console.error('[MobileMenu]', ...args)
    };

    // DOM元素缓存 - 避免重复查询DOM
    const elements = {
        mobileMenu: null,
        toggleButton: null,
        closeButton: null,
        menuContent: null,
        dropdownToggles: [],
        navLinks: []
    };

    // 初始化DOM元素引用
    function initElements() {
        try {
            elements.mobileMenu = document.querySelector(config.selectors.mobileMenu);
            elements.toggleButton = document.querySelector(config.selectors.toggleButton);
            elements.closeButton = document.querySelector(config.selectors.closeButton);
            elements.menuContent = document.querySelector(config.selectors.menuContent);
            elements.dropdownToggles = [...document.querySelectorAll(config.selectors.dropdownToggles)];
            elements.navLinks = [...document.querySelectorAll(config.selectors.navLinks)];

            // 验证关键元素是否存在
            const requiredElements = [
                { name: 'mobileMenu', element: elements.mobileMenu },
                { name: 'toggleButton', element: elements.toggleButton },
                { name: 'menuContent', element: elements.menuContent }
            ];

            const missingElements = requiredElements.filter(item => !item.element);
            if (missingElements.length > 0) {
                throw new Error(`Missing required elements: ${missingElements.map(item => item.name).join(', ')}`);
            }

            logger.log('DOM elements initialized successfully:', elements);
            return true;
        } catch (error) {
            logger.error('Failed to initialize elements:', error);
            return false;
        }
    }

    // 打开菜单
    function openMenu() {
        if (!elements.mobileMenu || !elements.menuContent) return;

        logger.log('Opening mobile menu');
        elements.mobileMenu.classList.remove('hidden');
        elements.mobileMenu.style.transition = `opacity ${config.animation.duration}ms ${config.animation.easing}`;
        elements.menuContent.style.transition = `transform ${config.animation.duration}ms ${config.animation.easing}`;

        // 触发重排以确保动画生效
        elements.mobileMenu.offsetHeight;

        elements.mobileMenu.classList.remove('opacity-0');
        elements.menuContent.classList.remove('translate-x-full');
        document.body.style.overflow = 'hidden';
    }

    // 关闭菜单
    function closeMenu() {
        if (!elements.mobileMenu || !elements.menuContent) return;

        logger.log('Closing mobile menu');
        elements.mobileMenu.classList.add('opacity-0');
        elements.menuContent.classList.add('translate-x-full');

        setTimeout(() => {
            elements.mobileMenu.classList.add('hidden');
            document.body.style.overflow = '';
        }, config.animation.duration);
    }

    // 切换下拉菜单
    function toggleDropdown(event) {
        const toggle = event.target.closest(config.selectors.dropdownToggles);
        if (!toggle) return;

        event.stopPropagation();
        const menu = toggle.nextElementSibling;
        const icon = toggle.querySelector('i');

        if (menu) {
            const isHidden = menu.classList.contains('hidden');
            logger.log(`Toggling dropdown: ${isHidden ? 'showing' : 'hiding'}`);

            menu.classList.toggle('hidden');
            if (icon) icon.classList.toggle('rotate-180');
        }
    }

    // 设置事件监听器
    function setupEventListeners() {
        // 使用事件委托处理所有菜单交互
        document.addEventListener('click', (event) => {

            // 菜单切换按钮点击
            if (event.target.closest(config.selectors.toggleButton)) {
                openMenu();
            }
            // 关闭按钮点击
            else if (event.target.closest(config.selectors.closeButton)) {
                closeMenu();
            }
            
            // 点击搜索框内部不关闭
            else if (event.target.closest('#search-container')) {
                console.log('Search container clicked - stopping propagation');
                event.stopPropagation();
                return;
            }
            // 点击购物车内部不关闭
            else if (event.target.closest('#cart-dropdown')) {
                console.log('Cart dropdown clicked - stopping propagation');
                event.stopPropagation();
                return;
            }
            // 点击用户菜单内部不关闭
            else if (event.target.closest('#user-not-login')) {
                console.log('User menu clicked - stopping propagation');
                event.stopPropagation();
                return;
            }
            // 点击关于我们下拉菜单内部不关闭
            else if (event.target.closest('.relative.group .absolute')) {
                event.stopPropagation();
                return;
            }
            // 点击菜单外部关闭
            else if (event.target === elements.mobileMenu) {
                closeMenu();
            }
            // 下拉菜单切换
            else if (event.target.closest(config.selectors.dropdownToggles)) {
                toggleDropdown(event);
            }
            // 导航链接点击
            else if (event.target.closest(config.selectors.navLinks)) {
                closeMenu();
            }
        });

        // 搜索功能实现
        const searchInput = document.getElementById('search-input');
        const searchIcon = document.getElementById('search-icon');
        const searchBtn = document.getElementById('search-btn');
        const mobileSearchInput = document.getElementById('mobile-search-input');
        const mobileSearchIcon = document.getElementById('mobile-search-icon');

        function handleSearch(inputElement) {
            const query = inputElement.value.trim();
            if (query) {
                window.location.href = `/search?query=${encodeURIComponent(query)}`;
            }
        }

        if (searchIcon) {
            searchIcon.addEventListener('click', () => handleSearch(searchInput));
        }
        if (searchBtn) {
            searchBtn.addEventListener('click', () => handleSearch(searchInput));
        }
        if (searchInput) {
            searchInput.addEventListener('keypress', (e) => {
                if (e.key === 'Enter') {
                    handleSearch(searchInput);
                }
            });
        }

        if (mobileSearchIcon) {
            mobileSearchIcon.addEventListener('click', () => handleSearch(mobileSearchInput));
        }

        if (mobileSearchInput) {
            mobileSearchInput.addEventListener('keypress', (e) => {
                if (e.key === 'Enter') {
                    handleSearch(mobileSearchInput);
                }
            });
        }

        logger.log('Event listeners setup completed');
    }

    // 初始化函数
    function init() {
            logger.log('Initializing mobile menu module');

            initElements() && setupEventListeners();

            // 暴露公共API（如果需要全局访问）
            window.MobileMenu = {
                open: openMenu,
                close: closeMenu,
                isOpen: () => elements.mobileMenu && !elements.mobileMenu.classList.contains('hidden')
            };
        }

        // 确保DOM加载完成后初始化，无论脚本何时执行
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', init);
        } else {
            init();
        }
    'use strict';
// 菜单逻辑代码
  })();