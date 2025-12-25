/**
 * 电商数据管理系统 - 前端JavaScript
 * 实现与后端API的交互和页面动态渲染
 */

// API基础URL
const API_BASE_URL = '/api';

// 分页状态
let currentPage = 0;
let totalPages = 0;
let currentSort = 'createdAt';
let currentDirection = 'desc';
let currentCategory = '';

/**
 * 页面加载完成后初始化
 */
document.addEventListener('DOMContentLoaded', function() {
    loadCategories();
    loadHotProducts();
    loadNewProducts();
    loadProducts();
});

/**
 * 加载分类列表
 */
async function loadCategories() {
    try {
        const response = await fetch(`${API_BASE_URL}/categories/top`);
        const result = await response.json();
        
        if (result.code === 200 && result.data) {
            renderCategories(result.data);
            populateCategoryFilter(result.data);
        }
    } catch (error) {
        console.error('Failed to load categories:', error);
        document.getElementById('categoryList').innerHTML = 
            '<div class="loading">分类加载失败，请刷新重试</div>';
    }
}

/**
 * 渲染分类列表
 */
function renderCategories(categories) {
    const container = document.getElementById('categoryList');
    
    // 定义分类图标（使用emoji作为简单示例）
    const icons = {
        '数码电子': '📱',
        '服装服饰': '👔',
        '家居生活': '🏠',
        '美妆个护': '💄',
        '食品饮料': '🍎'
    };
    
    container.innerHTML = categories.map(category => `
        <div class="category-card" onclick="filterByCategoryId(${category.id})">
            <div class="icon">${icons[category.name] || '📦'}</div>
            <h3>${category.name}</h3>
        </div>
    `).join('');
}

/**
 * 填充分类下拉筛选器
 */
function populateCategoryFilter(categories) {
    const select = document.getElementById('categoryFilter');
    categories.forEach(category => {
        const option = document.createElement('option');
        option.value = category.id;
        option.textContent = category.name;
        select.appendChild(option);
    });
}

/**
 * 加载热门商品
 */
async function loadHotProducts() {
    try {
        const response = await fetch(`${API_BASE_URL}/products/hot`);
        const result = await response.json();
        
        if (result.code === 200 && result.data) {
            renderProductList(result.data, 'hotProducts');
        }
    } catch (error) {
        console.error('Failed to load hot products:', error);
        document.getElementById('hotProducts').innerHTML = 
            '<div class="loading">热门商品加载失败</div>';
    }
}

/**
 * 加载新品
 */
async function loadNewProducts() {
    try {
        const response = await fetch(`${API_BASE_URL}/products/new`);
        const result = await response.json();
        
        if (result.code === 200 && result.data) {
            renderProductList(result.data, 'newProducts');
        }
    } catch (error) {
        console.error('Failed to load new products:', error);
        document.getElementById('newProducts').innerHTML = 
            '<div class="loading">新品加载失败</div>';
    }
}

/**
 * 加载商品列表（分页）
 */
async function loadProducts(page = 0) {
    try {
        let url = `${API_BASE_URL}/products?page=${page}&size=12&sortBy=${currentSort}&direction=${currentDirection}`;
        
        if (currentCategory) {
            url = `${API_BASE_URL}/products/category/${currentCategory}?page=${page}&size=12`;
        }
        
        const response = await fetch(url);
        const result = await response.json();
        
        if (result.code === 200 && result.data) {
            currentPage = result.data.page;
            totalPages = result.data.totalPages;
            renderProductList(result.data.content, 'productList');
            renderPagination();
        }
    } catch (error) {
        console.error('Failed to load products:', error);
        document.getElementById('productList').innerHTML = 
            '<div class="loading">商品加载失败，请刷新重试</div>';
    }
}

/**
 * 获取商品图片URL
 * 根据商品类别生成对应的占位图
 */
function getProductImage(product) {
    // 根据分类名称选择不同的图片主题
    const categoryImages = {
        '数码电子': 'https://picsum.photos/seed/tech',
        '手机通讯': 'https://picsum.photos/seed/phone',
        '电脑办公': 'https://picsum.photos/seed/laptop',
        '服装服饰': 'https://picsum.photos/seed/fashion',
        '男装': 'https://picsum.photos/seed/menswear',
        '女装': 'https://picsum.photos/seed/dress',
        '家居生活': 'https://picsum.photos/seed/home',
        '家具': 'https://picsum.photos/seed/furniture',
        '厨具': 'https://picsum.photos/seed/kitchen',
        '美妆个护': 'https://picsum.photos/seed/beauty',
        '食品饮料': 'https://picsum.photos/seed/food'
    };
    
    // 使用商品ID作为种子确保同一商品图片一致
    const seed = product.id || Math.random().toString(36).substr(2, 9);
    const categoryBase = categoryImages[product.categoryName] || 'https://picsum.photos/seed/product';
    
    return `${categoryBase}${seed}/300/300`;
}

/**
 * 渲染商品列表
 */
function renderProductList(products, containerId) {
    const container = document.getElementById(containerId);
    
    if (!products || products.length === 0) {
        container.innerHTML = '<div class="loading">暂无商品</div>';
        return;
    }
    
    container.innerHTML = products.map(product => {
        const imageUrl = getProductImage(product);
        return `
        <div class="product-card" onclick="viewProduct(${product.id})">
            <div class="product-image">
                <img src="${imageUrl}" alt="${product.name}" loading="lazy" onerror="this.src='https://via.placeholder.com/300x300/e0e0e0/666?text=${encodeURIComponent(product.name.substr(0,4))}'">
            </div>
            <div class="product-info">
                <div class="product-tags">
                    ${product.isHot ? '<span class="tag hot">热门</span>' : ''}
                    ${product.isNew ? '<span class="tag new">新品</span>' : ''}
                    ${product.isRecommend ? '<span class="tag recommend">推荐</span>' : ''}
                </div>
                <h3>${product.name}</h3>
                <p class="subtitle">${product.subtitle || ''}</p>
                <div class="price">
                    <span class="current-price">¥${formatPrice(product.price)}</span>
                    ${product.originalPrice ? `<span class="original-price">¥${formatPrice(product.originalPrice)}</span>` : ''}
                </div>
                <div class="meta">
                    <span>品牌: ${product.brand || '-'}</span>
                    <span>销量: ${product.sales || 0}</span>
                </div>
            </div>
        </div>
    `;
    }).join('');
}

/**
 * 渲染分页控件
 */
function renderPagination() {
    const container = document.getElementById('pagination');
    
    if (totalPages <= 1) {
        container.innerHTML = '';
        return;
    }
    
    let html = '';
    
    // 上一页
    html += `<button ${currentPage === 0 ? 'disabled' : ''} onclick="goToPage(${currentPage - 1})">上一页</button>`;
    
    // 页码
    const startPage = Math.max(0, currentPage - 2);
    const endPage = Math.min(totalPages - 1, currentPage + 2);
    
    if (startPage > 0) {
        html += `<button onclick="goToPage(0)">1</button>`;
        if (startPage > 1) {
            html += `<span>...</span>`;
        }
    }
    
    for (let i = startPage; i <= endPage; i++) {
        html += `<button class="${i === currentPage ? 'active' : ''}" onclick="goToPage(${i})">${i + 1}</button>`;
    }
    
    if (endPage < totalPages - 1) {
        if (endPage < totalPages - 2) {
            html += `<span>...</span>`;
        }
        html += `<button onclick="goToPage(${totalPages - 1})">${totalPages}</button>`;
    }
    
    // 下一页
    html += `<button ${currentPage === totalPages - 1 ? 'disabled' : ''} onclick="goToPage(${currentPage + 1})">下一页</button>`;
    
    container.innerHTML = html;
}

/**
 * 跳转到指定页
 */
function goToPage(page) {
    if (page >= 0 && page < totalPages) {
        loadProducts(page);
        // 滚动到商品列表顶部
        document.getElementById('products').scrollIntoView({ behavior: 'smooth' });
    }
}

/**
 * 搜索商品
 */
async function searchProducts() {
    const keyword = document.getElementById('searchInput').value.trim();
    
    if (!keyword) {
        loadProducts();
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/products/search?keyword=${encodeURIComponent(keyword)}&page=0&size=12`);
        const result = await response.json();
        
        if (result.code === 200 && result.data) {
            currentPage = result.data.page;
            totalPages = result.data.totalPages;
            renderProductList(result.data.content, 'productList');
            renderPagination();
            
            // 滚动到商品列表
            document.getElementById('products').scrollIntoView({ behavior: 'smooth' });
        }
    } catch (error) {
        console.error('Search failed:', error);
        alert('搜索失败，请重试');
    }
}

/**
 * 按分类筛选
 */
function filterByCategory() {
    currentCategory = document.getElementById('categoryFilter').value;
    currentPage = 0;
    loadProducts();
}

/**
 * 通过分类ID筛选
 */
function filterByCategoryId(categoryId) {
    currentCategory = categoryId;
    document.getElementById('categoryFilter').value = categoryId;
    currentPage = 0;
    loadProducts();
    document.getElementById('products').scrollIntoView({ behavior: 'smooth' });
}

/**
 * 商品排序
 */
function sortProducts() {
    const sortValue = document.getElementById('sortBy').value;
    const [sort, direction] = sortValue.split('-');
    currentSort = sort;
    currentDirection = direction;
    currentPage = 0;
    loadProducts();
}

/**
 * 查看商品详情
 */
function viewProduct(productId) {
    window.location.href = `detail.html?id=${productId}`;
}

/**
 * 滚动到商品区域
 */
function scrollToProducts() {
    document.getElementById('products').scrollIntoView({ behavior: 'smooth' });
}

/**
 * 格式化价格
 */
function formatPrice(price) {
    if (!price) return '0.00';
    return parseFloat(price).toFixed(2);
}

/**
 * 回车键搜索
 */
document.addEventListener('keypress', function(e) {
    if (e.key === 'Enter' && document.activeElement.id === 'searchInput') {
        searchProducts();
    }
});
