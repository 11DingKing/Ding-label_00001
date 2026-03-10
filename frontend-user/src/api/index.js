import request from "./request";

export const login = (data) => request.post("/auth/login", data);
export const getCategoryList = () => request.get("/category/list");
export const getDishByCategory = (categoryId) =>
  request.get("/dish/listByCategory", { params: { categoryId } });
export const getRandomDish = (count = 1) =>
  request.get("/dish/random", { params: { count } });
export const submitOrder = (data) => request.post("/order/save", data);
export const getTodayOrders = () => request.get("/order/today");
export const getMyOrders = (params) => request.get("/order/my", { params });
export const getWishlist = () => request.get("/wishlist/list");
export const addWishlist = (data) => request.post("/wishlist/save", data);
export const deleteWishlist = (id) => request.delete(`/wishlist/${id}`);

// 留言相关API
export const getMessages = (params) => request.get("/messages", { params });
export const createMessage = (data) => request.post("/messages", data);
export const getUnreadCount = () => request.get("/messages/unread");
export const markAsRead = (id) => request.put(`/messages/${id}/read`);
export const markAllAsRead = () => request.put("/messages/read-all");
export const deleteMessage = (id) => request.delete(`/messages/${id}`);
