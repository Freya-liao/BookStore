/* ============================================================
   啊嘉书屋 - 前端业务逻辑（Vue3 + Axios）
   依赖：index.html 中先加载 Vue3 和 Axios 的 CDN
   ============================================================ */

// ---------- 全局请求配置 ----------
axios.defaults.baseURL = 'http://localhost:8080';
axios.defaults.timeout = 15000;
axios.interceptors.request.use(config => {
    const token = localStorage.getItem('bookstore_token');
    if (token) config.headers.Authorization = 'Bearer ' + token;
    return config;
});
axios.interceptors.response.use(
    res => {
        const body = res.data;
        if (body && body.code === 200) return body.data;
        toast(body ? body.message : '请求失败');
        return Promise.reject(body);
    },
    err => {
        if (err.response && err.response.status === 401) {
            toast('请先登录');
            localStorage.removeItem('bookstore_token');
        } else {
            toast('网络异常，请检查后端服务是否已启动');
        }
        return Promise.reject(err);
    }
);
function toast(msg) {
    const el = document.createElement('div');
    el.className = 'toast';
    el.textContent = msg;
    document.body.appendChild(el);
    setTimeout(() => el.remove(), 2500);
}

const { createApp } = Vue;
createApp({
    data() {
        return {
            view: 'home',
            token: localStorage.getItem('bookstore_token') || '',
            user: {},
            defaultAvatar: 'https://picsum.photos/seed/avatar/100/100',
            query: { keyword: '', categoryId: null, sort: 'new', current: 1, size: 12 },
            books: [], categories: [], total: 0, pages: 1,
            cart: [], cartCount: 0, favorites: [],
            addresses: [], showAddressForm: false, addressForm: {},
            orders: [], orderStatus: null,
            orderStatuses: [
                {val:0,text:'待付款'},{val:1,text:'待发货'},{val:2,text:'待收货'},{val:3,text:'已完成'},{val:4,text:'已取消'}
            ],
            detailBook: null, isFav: false, comments: [], commentText: '',
            showLogin: false, showRegister: false,
            loginForm: { username: '', password: '' },
            registerForm: { username: '', password: '', nickname: '' },
            profileForm: { nickname: '' },
            showCheckout: false, checkoutAddressId: null,
            adminTab: 'book', adminQuery: { keyword: '', current: 1, size: 20 },
            adminBooks: [], adminOrders: [], adminComments: [],
            stats: {}, showBookForm: false, bookForm: {},
            toastMsg: ''
        };
    },
    computed: {
        isAdmin() { return this.user && this.user.role === 'admin'; },
        cartTotal() {
            return this.cart.filter(i => i.selected === 1)
                .reduce((sum, i) => sum + Number(i.subtotal || 0), 0).toFixed(2);
        }
    },
    created() {
        this.loadCategories();
        this.loadBooks();
        if (this.token) this.loadUserInfo();
    },
    methods: {
        imgErr(e) { e.target.src = this.defaultAvatar; },
        showToast(msg) { this.toastMsg = msg; setTimeout(() => this.toastMsg = '', 2000); },
        go(view) {
            this.view = view;
            if (view === 'home') this.loadBooks();
            if (view === 'cart') this.loadCart();
            if (view === 'orders') this.loadOrders(null);
            if (view === 'address') this.loadAddresses();
            if (view === 'profile') { this.loadUserInfo(); this.loadFavorites(); }
            if (view === 'admin') this.switchAdminTab('book');
        },
        /* ---------- 图书 ---------- */
        async loadBooks() {
            try {
                const data = await axios.get('/book/list', { params: this.query });
                this.books = data.records; this.total = data.total; this.pages = data.pages;
            } catch (e) {}
        },
        changePage(p) { this.query.current = p; this.loadBooks(); },
        filterCategory(id) { this.query.categoryId = id; this.query.current = 1; this.loadBooks(); },
        async loadCategories() {
            try { this.categories = await axios.get('/category/list'); } catch (e) {}
        },
        async openDetail(id) {
            try {
                this.detailBook = await axios.get('/book/' + id);
                this.comments = await axios.get('/book/' + id + '/comments');
                this.isFav = this.token ? await axios.get('/favorite/is/' + id) : false;
            } catch (e) {}
        },
        /* ---------- 登录注册 ---------- */
        async doLogin() {
            try {
                const token = await axios.post('/user/login', this.loginForm);
                localStorage.setItem('bookstore_token', token);
                this.token = token;
                this.showLogin = false;
                await this.loadUserInfo();
                await this.loadCart();
                toast('登录成功');
            } catch (e) {}
        },
        async doRegister() {
            try {
                await axios.post('/user/register', this.registerForm);
                this.showRegister = false;
                toast('注册成功，请登录');
            } catch (e) {}
        },
        logout() {
            localStorage.removeItem('bookstore_token');
            this.token = ''; this.user = {}; this.cart = []; this.favorites = [];
            this.go('home'); toast('已退出登录');
        },
        async loadUserInfo() {
            try {
                this.user = await axios.get('/user/info');
                this.profileForm.nickname = this.user.nickname;
            } catch (e) {}
        },
        async saveProfile() {
            try {
                await axios.put('/user/info', { nickname: this.profileForm.nickname });
                await this.loadUserInfo(); toast('资料已保存');
            } catch (e) {}
        },
        async uploadAvatar(e) {
            const file = e.target.files[0]; if (!file) return;
            const fd = new FormData(); fd.append('file', file);
            try {
                const url = await axios.post('/user/avatar', fd, { headers: {'Content-Type':'multipart/form-data'} });
                this.user.image = url; toast('头像上传成功');
            } catch (err) { toast('上传失败：请先配置阿里云 OSS'); }
        },
        /* ---------- 购物车 ---------- */
        async loadCart() {
            if (!this.token) return;
            try { this.cart = await axios.get('/cart/list'); this.cartCount = await axios.get('/cart/count'); } catch (e) {}
        },
        async addToCart(book) {
            if (!this.token) { this.showLogin = true; return; }
            try {
                await axios.post('/cart', { bookId: book.id, quantity: 1 });
                await this.loadCart(); toast('已加入购物车');
            } catch (e) {}
        },
        async changeQty(item, e) {
            try {
                await axios.put('/cart', { bookId: item.bookId, quantity: Number(e.target.value) });
                await this.loadCart();
            } catch (err) { await this.loadCart(); }
        },
        async updateCart(item) {
            try { await axios.put('/cart', { bookId: item.bookId, selected: item.selected }); await this.loadCart(); } catch (e) {}
        },
        async removeCart(bookId) {
            try { await axios.delete('/cart/' + bookId); await this.loadCart(); toast('已删除'); } catch (e) {}
        },
        async openCheckout() {
            if (!this.token) { this.showLogin = true; return; }
            try {
                this.addresses = await axios.get('/address/list');
                if (this.addresses.length) this.checkoutAddressId = (this.addresses.find(a => a.isDefault === 1) || this.addresses[0]).id;
                this.showCheckout = true;
            } catch (e) {}
        },
        async doCheckout() {
            try {
                const orderId = await axios.post('/order/submit', { addressId: this.checkoutAddressId });
                this.showCheckout = false;
                await this.loadCart();
                toast('下单成功，订单ID：' + orderId);
                this.go('orders');
            } catch (e) {}
        },
        /* ---------- 订单 ---------- */
        async loadOrders(status) {
            if (!this.token) return;
            this.orderStatus = status;
            try {
                const data = await axios.get('/order/list', { params: { current:1, size:20, status: status } });
                this.orders = data.records;
            } catch (e) {}
        },
        async payOrder(id) { try { await axios.put('/order/'+id+'/pay'); await this.loadOrders(this.orderStatus); toast('支付成功'); } catch(e){} },

        async cancelOrder(id) { try { await axios.put('/order/'+id+'/cancel'); await this.loadOrders(this.orderStatus); toast('订单已取消'); } catch(e){} },
        async finishOrder(id) { try { await axios.put('/order/'+id+'/finish'); await this.loadOrders(this.orderStatus); toast('已确认收货'); } catch(e){} },

        /* ---------- 收货地址（增删改查 + 设默认） ---------- */
        async loadAddresses() {
            if (!this.token) { this.showLogin = true; return; }
            try { this.addresses = await axios.get('/address/list'); } catch (e) {}
        },
        /* 打开表单：传 null 表示新增，传地址对象表示编辑 */
        openAddrForm(addr) {
            this.addressForm = addr
                ? { id: addr.id, receiverName: addr.receiverName, receiverPhone: addr.receiverPhone, detailAddress: addr.detailAddress, isDefault: addr.isDefault }
                : { id: null, receiverName: '', receiverPhone: '', detailAddress: '', isDefault: 0 };
            this.showAddressForm = true;
        },
        /* 保存：带 id 走 PUT（编辑），不带 id 走 POST（新增） */
        async saveAddress() {
            const f = this.addressForm;
            if (!f.receiverName || !f.receiverPhone || !f.detailAddress) { toast('请填写完整信息'); return; }
            const dto = {
                receiverName: f.receiverName,
                receiverPhone: f.receiverPhone,
                detailAddress: f.detailAddress,
                isDefault: f.isDefault ? 1 : 0
            };
            if (f.id) dto.id = f.id;
            try {
                if (f.id) await axios.put('/address', dto);
                else await axios.post('/address', dto);
                this.showAddressForm = false;
                await this.loadAddresses();
                toast(f.id ? '修改成功' : '添加成功');
            } catch (e) {}
        },
        async deleteAddr(id) {
            if (!confirm('确定删除这个地址吗？')) return;
            try { await axios.delete('/address/' + id); await this.loadAddresses(); toast('已删除'); } catch (e) {}
        },
        async setDefaultAddr(id) {
            try { await axios.put('/address/' + id + '/default'); await this.loadAddresses(); toast('已设为默认'); } catch (e) {}
        },
        /* ---------- 收藏 / 评论 ---------- */
        async toggleFav(bookId) {
            if (!this.token) { this.showLogin = true; return; }
            try {
                this.isFav = await axios.post('/favorite/' + bookId);
                this.detailBook.favoriteCount += this.isFav ? 1 : -1;
                toast(this.isFav ? '收藏成功' : '已取消收藏');
            } catch (e) {}
        },
        async loadFavorites() {
            try { const d = await axios.get('/favorite/list', { params:{current:1,size:12} }); this.favorites = d.records; } catch(e){}
        },
        async postComment() {
            try {
                await axios.post('/comment', { bookId: this.detailBook.id, content: this.commentText });
                this.commentText = '';
                this.comments = await axios.get('/book/' + this.detailBook.id + '/comments');
                toast('评论发表成功');
            } catch (e) {}
        },
        /* ---------- 管理后台 ---------- */
        async switchAdminTab(tab) {
            this.adminTab = tab;
            if (tab === 'book') await this.loadAdminBooks();
            if (tab === 'order') await this.loadAdminOrders();
            if (tab === 'comment') await this.loadAdminComments();
            try { this.stats = await axios.get('/admin/statistics/overview'); } catch(e){}
        },
        async loadAdminBooks() {
            try { const d = await axios.get('/admin/book/list', { params: this.adminQuery }); this.adminBooks = d.records; } catch(e){}
        },
        async loadAdminOrders() {
            try { const d = await axios.get('/admin/order/list', { params:{current:1,size:30} }); this.adminOrders = d.records; } catch(e){}
        },
        async loadAdminComments() {
            try { const d = await axios.get('/admin/comment/list', { params:{current:1,size:30} }); this.adminComments = d.records; } catch(e){}
        },
        openBookForm(book) {
            this.bookForm = book ? Object.assign({}, book) : { bookName:'', author:'', price:null, stock:0, cover:'', description:'', categoryId:1, status:1 };
            this.showBookForm = true;
        },
        async uploadBookCover(e) {
            const file = e.target.files[0]; if (!file) return;
            const fd = new FormData(); fd.append('file', file);
            try { this.bookForm.cover = await axios.post('/file/upload', fd, { headers:{'Content-Type':'multipart/form-data'} }); toast('封面已上传'); }
            catch (err) { toast('上传失败：请先配置阿里云 OSS'); }
        },
        async saveBook() {
            try {
                if (this.bookForm.id) await axios.put('/admin/book/' + this.bookForm.id, this.bookForm);
                else await axios.post('/admin/book', this.bookForm);
                this.showBookForm = false; await this.loadAdminBooks(); toast('保存成功');
            } catch (e) {}
        },
        async toggleBookStatus(id) { try { await axios.put('/admin/book/'+id+'/status'); await this.loadAdminBooks(); } catch(e){} },
        async deleteBook(id) { if(confirm('确定删除该图书吗？')) { try { await axios.delete('/admin/book/'+id); await this.loadAdminBooks(); toast('已删除'); } catch(e){} } },
        async adminDeliver(id) { try { await axios.put('/admin/order/'+id+'/deliver'); await this.loadAdminOrders(); toast('已发货'); } catch(e){} },
        async adminFinish(id) { try { await axios.put('/admin/order/'+id+'/finish'); await this.loadAdminOrders(); toast('订单已完成'); } catch(e){} },
        async adminDeleteOrder(id) { if(confirm('确定删除该订单吗？')) { try { await axios.delete('/admin/order/'+id); await this.loadAdminOrders(); } catch(e){} } },
        async adminDeleteComment(id) { if(confirm('确定删除该评论吗？')) { try { await axios.delete('/admin/comment/'+id); await this.loadAdminComments(); } catch(e){} } },

    }
}).mount('#app');
