import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { User, Package, Star, Edit3, Save, X } from "lucide-react";
import { AuthService } from "../../utils/auth";
import apiService from "../../services/api";
import { FeedbackSection } from "../../components/FeedbackSection";

export default function Profile() {
    const [user, setUser] = useState(null);
    const [orders, setOrders] = useState([]);
    const [isEditing, setIsEditing] = useState(false);
    const [editForm, setEditForm] = useState({});
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [activeTab, setActiveTab] = useState("profile");
    const navigate = useNavigate();

    useEffect(() => {
        if (!AuthService.isAuthenticated()) {
            navigate("/login");
            return;
        }
        loadUserData();
    }, [navigate]);

    const loadUserData = async () => {
        try {
            setLoading(true);
            const [userData, ordersData] = await Promise.all([
                apiService.getUserProfile(),
                apiService.getUserOrders()
            ]);
            
            console.log("DEBUG: User data received:", userData);
            console.log("DEBUG: Orders data received:", ordersData);
            
            setUser(userData);
            setOrders(ordersData || []);
            setEditForm({
                name: userData.name || "",
                phone: userData.phone || "",
                address: userData.address || "",
                city: userData.city || "",
                state: userData.state || "",
                zipCode: userData.zipCode || "",
                country: userData.country || ""
            });
        } catch (error) {
            console.error("Error loading user data:", error);
            setError("Failed to load user data. Please try again.");
        } finally {
            setLoading(false);
        }
    };

    const handleEdit = () => {
        setIsEditing(true);
    };

    const handleCancel = () => {
        setIsEditing(false);
        setEditForm({
            name: user.name || "",
            phone: user.phone || "",
            address: user.address || "",
            city: user.city || "",
            state: user.state || "",
            zipCode: user.zipCode || "",
            country: user.country || ""
        });
    };

    const handleSave = async () => {
        try {
            const updatedUser = await apiService.updateUserProfile(editForm);
            setUser(updatedUser);
            setIsEditing(false);
            setError(null);
        } catch (error) {
            console.error("Error updating profile:", error);
            setError("Failed to update profile. Please try again.");
        }
    };

    const handleInputChange = (field, value) => {
        setEditForm(prev => ({ ...prev, [field]: value }));
    };

    const formatDate = (dateString) => {
        return new Date(dateString).toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'long',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    };

    const getStatusColor = (status) => {
        switch (status) {
            case 'processing': return 'bg-blue-100 text-blue-800';
            case 'shipped': return 'bg-yellow-100 text-yellow-800';
            case 'delivered': return 'bg-green-100 text-green-800';
            case 'cancelled': return 'bg-red-100 text-red-800';
            default: return 'bg-gray-100 text-gray-800';
        }
    };

    if (loading) {
        return (
            <div className="min-h-screen bg-amber-50 flex items-center justify-center">
                <div className="text-center">
                    <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-amber-600 mx-auto"></div>
                    <p className="mt-4 text-gray-600">Loading profile...</p>
                </div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="min-h-screen bg-amber-50 flex items-center justify-center">
                <div className="text-center">
                    <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
                        {error}
                    </div>
                    <button
                        onClick={loadUserData}
                        className="bg-amber-600 text-white px-4 py-2 rounded hover:bg-amber-700"
                    >
                        Try Again
                    </button>
                </div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-amber-50">
            <div className="bg-white shadow-sm">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
                    <div className="flex items-center gap-4">
                        <h1 className="text-2xl font-bold text-gray-900">My Profile</h1>
                    </div>
                </div>
            </div>

            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                {/* Tab Navigation */}
                <div className="mb-8">
                    <nav className="flex space-x-8">
                        <button
                            onClick={() => setActiveTab("profile")}
                            className={`py-2 px-1 border-b-2 font-medium text-sm ${
                                activeTab === "profile"
                                    ? "border-amber-500 text-amber-600"
                                    : "border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300"
                            }`}
                        >
                            <User className="inline-block w-4 h-4 mr-2" />
                            Profile
                        </button>
                        <button
                            onClick={() => setActiveTab("orders")}
                            className={`py-2 px-1 border-b-2 font-medium text-sm ${
                                activeTab === "orders"
                                    ? "border-amber-500 text-amber-600"
                                    : "border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300"
                            }`}
                        >
                            <Package className="inline-block w-4 h-4 mr-2" />
                            Order History ({orders.length})
                        </button>
                        <button
                            onClick={() => setActiveTab("feedback")}
                            className={`py-2 px-1 border-b-2 font-medium text-sm ${
                                activeTab === "feedback"
                                    ? "border-amber-500 text-amber-600"
                                    : "border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300"
                            }`}
                        >
                            <Star className="inline-block w-4 h-4 mr-2" />
                            Feedback
                        </button>
                    </nav>
                </div>

                {/* Profile Tab */}
                {activeTab === "profile" && (
                    <div className="bg-white rounded-xl shadow-sm p-6">
                        <div className="flex justify-between items-center mb-6">
                            <h2 className="text-xl font-semibold text-gray-900">Personal Information</h2>
                            {!isEditing ? (
                                <button
                                    onClick={handleEdit}
                                    className="flex items-center gap-2 bg-amber-600 text-white px-4 py-2 rounded-lg hover:bg-amber-700 transition-colors"
                                >
                                    <Edit3 className="w-4 h-4" />
                                    Edit Profile
                                </button>
                            ) : (
                                <div className="flex gap-2">
                                    <button
                                        onClick={handleSave}
                                        className="flex items-center gap-2 bg-green-600 text-white px-4 py-2 rounded-lg hover:bg-green-700 transition-colors"
                                    >
                                        <Save className="w-4 h-4" />
                                        Save
                                    </button>
                                    <button
                                        onClick={handleCancel}
                                        className="flex items-center gap-2 bg-gray-600 text-white px-4 py-2 rounded-lg hover:bg-gray-700 transition-colors"
                                    >
                                        <X className="w-4 h-4" />
                                        Cancel
                                    </button>
                                </div>
                            )}
                        </div>

                        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-2">Name</label>
                                {isEditing ? (
                                    <input
                                        type="text"
                                        value={editForm.name}
                                        onChange={(e) => handleInputChange('name', e.target.value)}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-amber-500"
                                    />
                                ) : (
                                    <p className="text-gray-900">{user.name || "Not provided"}</p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-2">Email</label>
                                <p className="text-gray-900">{user.email}</p>
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-2">Phone</label>
                                {isEditing ? (
                                    <input
                                        type="text"
                                        value={editForm.phone}
                                        onChange={(e) => handleInputChange('phone', e.target.value)}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-amber-500"
                                    />
                                ) : (
                                    <p className="text-gray-900">{user.phone || "Not provided"}</p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-2">Address</label>
                                {isEditing ? (
                                    <input
                                        type="text"
                                        value={editForm.address}
                                        onChange={(e) => handleInputChange('address', e.target.value)}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-amber-500"
                                    />
                                ) : (
                                    <p className="text-gray-900">{user.address || "Not provided"}</p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-2">City</label>
                                {isEditing ? (
                                    <input
                                        type="text"
                                        value={editForm.city}
                                        onChange={(e) => handleInputChange('city', e.target.value)}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-amber-500"
                                    />
                                ) : (
                                    <p className="text-gray-900">{user.city || "Not provided"}</p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-2">State</label>
                                {isEditing ? (
                                    <input
                                        type="text"
                                        value={editForm.state}
                                        onChange={(e) => handleInputChange('state', e.target.value)}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-amber-500"
                                    />
                                ) : (
                                    <p className="text-gray-900">{user.state || "Not provided"}</p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-2">ZIP Code</label>
                                {isEditing ? (
                                    <input
                                        type="text"
                                        value={editForm.zipCode}
                                        onChange={(e) => handleInputChange('zipCode', e.target.value)}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-amber-500"
                                    />
                                ) : (
                                    <p className="text-gray-900">{user.zipCode || "Not provided"}</p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-2">Country</label>
                                {isEditing ? (
                                    <input
                                        type="text"
                                        value={editForm.country}
                                        onChange={(e) => handleInputChange('country', e.target.value)}
                                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-amber-500"
                                    />
                                ) : (
                                    <p className="text-gray-900">{user.country || "Not provided"}</p>
                                )}
                            </div>
                        </div>
                    </div>
                )}

                {/* Orders Tab */}
                {activeTab === "orders" && (
                    <div className="bg-white rounded-xl shadow-sm p-6">
                        <h2 className="text-xl font-semibold text-gray-900 mb-6">Order History</h2>
                        
                        {orders.length === 0 ? (
                            <div className="text-center py-12">
                                <Package className="w-16 h-16 text-gray-400 mx-auto mb-4" />
                                <h3 className="text-lg font-medium text-gray-900 mb-2">No orders yet</h3>
                                <p className="text-gray-600 mb-6">Start shopping to see your order history here.</p>
                                <button
                                    onClick={() => navigate("/books")}
                                    className="bg-amber-600 text-white px-6 py-3 rounded-lg hover:bg-amber-700 transition-colors"
                                >
                                    Browse Books
                                </button>
                            </div>
                        ) : (
                            <div className="space-y-6">
                                {orders.map((order) => (
                                    <div key={order.id} className="border border-gray-200 rounded-lg p-6">
                                        <div className="flex justify-between items-start mb-4">
                                            <div>
                                                <h3 className="text-lg font-semibold text-gray-900">
                                                    Order #{order.orderNumber}
                                                </h3>
                                                <p className="text-sm text-gray-600">
                                                    Placed on {formatDate(order.createdAt)}
                                                </p>
                                            </div>
                                            <span className={`px-3 py-1 rounded-full text-xs font-medium ${getStatusColor(order.status)}`}>
                                                {order.status.charAt(0).toUpperCase() + order.status.slice(1)}
                                            </span>
                                        </div>

                                        <div className="mb-4">
                                            <h4 className="font-medium text-gray-900 mb-2">Order Items:</h4>
                                            <div className="space-y-2">
                                                {order.items && order.items.map((item, index) => (
                                                    <div key={index} className="flex items-center gap-4 p-3 bg-gray-50 rounded">
                                                        {item.image && (
                                                            <img
                                                                src={item.image}
                                                                alt={item.title}
                                                                className="w-16 h-16 object-cover rounded"
                                                            />
                                                        )}
                                                        <div className="flex-1">
                                                            <h5 className="font-medium text-gray-900">{item.title}</h5>
                                                            <p className="text-sm text-gray-600">by {item.author}</p>
                                                            <p className="text-sm text-gray-600">
                                                                Qty: {item.quantity} × ${item.price}
                                                            </p>
                                                        </div>
                                                        <div className="text-right">
                                                            <p className="font-medium text-gray-900">
                                                                ${(item.price * item.quantity).toFixed(2)}
                                                            </p>
                                                        </div>
                                                    </div>
                                                ))}
                                            </div>
                                        </div>

                                        <div className="border-t pt-4">
                                            <div className="flex justify-between items-center">
                                                <div className="text-sm text-gray-600">
                                                    <p>Shipping: {order.shippingInfo?.address}, {order.shippingInfo?.city}</p>
                                                    <p>Payment: {order.paymentInfo?.nameOnCard}</p>
                                                </div>
                                                <div className="text-right">
                                                    <p className="text-lg font-semibold text-gray-900">
                                                        Total: ${order.total?.toFixed(2)}
                                                    </p>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        )}
                    </div>
                )}

                {/* Feedback Tab */}
                {activeTab === "feedback" && (
                    <div className="bg-white rounded-xl shadow-sm p-6">
                        <h2 className="text-xl font-semibold text-gray-900 mb-6">Share Your Feedback</h2>
                        <FeedbackSection />
                    </div>
                )}
            </div>
        </div>
    );
} 