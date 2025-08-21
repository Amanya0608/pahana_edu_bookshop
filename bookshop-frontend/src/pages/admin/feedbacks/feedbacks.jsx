import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { Trash2, Star, MessageSquare, AlertTriangle } from "lucide-react";
import { AuthService } from "../../../utils/auth";
import apiService from "../../../services/api";

export default function AdminFeedbacks() {
    const [feedbacks, setFeedbacks] = useState([]);
    const [filteredFeedbacks, setFilteredFeedbacks] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [feedbackToDelete, setFeedbackToDelete] = useState(null);
    const [showDeleteModal, setShowDeleteModal] = useState(false);
    const [currentPage, setCurrentPage] = useState(1);
    const feedbacksPerPage = 10;

    const navigate = useNavigate();

    useEffect(() => {
        if (!AuthService.isAuthenticated()) {
            navigate("/login");
            return;
        }

        if (!AuthService.getCurrentUser()?.isAdmin) {
            navigate("/");
            return;
        }

        fetchAllFeedbacks();
    }, [navigate]);

    useEffect(() => {
        filterFeedbacks();
    }, [feedbacks, searchTerm]);

    const fetchAllFeedbacks = async () => {
        try {
            setLoading(true);
            setError(null);
            
            console.log("Loading feedbacks...");
            const response = await apiService.getAllFeedbacksAdmin(0, 100);
            console.log("Feedbacks response:", response);
            
            if (Array.isArray(response)) {
                setFeedbacks(response);
            } else {
                console.error("Unexpected response format:", response);
                setError("Invalid response format from server");
            }
        } catch (error) {
            console.error("Failed to fetch feedbacks:", error);
            setError("Failed to load feedbacks. Please try again.");
        } finally {
            setLoading(false);
        }
    };

    // Debug function to check authentication
    const debugAuth = () => {
        AuthService.debugAuthState();
        
        // Test API call
        console.log("Testing API call...");
        apiService.getAllFeedbacksAdmin(0, 10)
            .then(response => {
                console.log("API call successful:", response);
            })
            .catch(error => {
                console.error("API call failed:", error);
            });
    };

    const filterFeedbacks = () => {
        let filtered = feedbacks.filter((feedback) => {
            const customerName = feedback.customerName || "";
            const comment = feedback.comment || "";
            const bookTitle = feedback.book?.title || "";
            const searchLower = searchTerm.toLowerCase();

            return (
                customerName.toLowerCase().includes(searchLower) ||
                comment.toLowerCase().includes(searchLower) ||
                bookTitle.toLowerCase().includes(searchLower)
            );
        });

        setFilteredFeedbacks(filtered);
    };

    const handleDeleteClick = (feedback) => {
        setFeedbackToDelete(feedback);
        setShowDeleteModal(true);
    };

    const handleDeleteConfirm = async () => {
        if (!feedbackToDelete) return;

        try {
            await apiService.deleteFeedback(feedbackToDelete.id);
            setShowDeleteModal(false);
            setFeedbackToDelete(null);

            // Refresh feedback list
            fetchAllFeedbacks();
        } catch (error) {
            console.error("Failed to delete feedback:", error);
            setError("Failed to delete feedback. Please try again.");
        }
    };

    const handlePageChange = (page) => {
        setCurrentPage(page);
    };

    const [searchTerm, setSearchTerm] = useState("");

    // Pagination
    const totalPages = Math.ceil(filteredFeedbacks.length / feedbacksPerPage);
    const startIndex = (currentPage - 1) * feedbacksPerPage;
    const endIndex = startIndex + feedbacksPerPage;
    const currentFeedbacks = filteredFeedbacks.slice(startIndex, endIndex);

    // FeedbackCard component
    const FeedbackCard = ({ feedback, onDelete }) => (
        <div className="bg-white rounded-lg shadow-md p-6 border border-gray-200">
            <div className="flex justify-between items-start mb-4">
                <div className="flex items-center space-x-3">
                    <div className="w-10 h-10 bg-gradient-to-r from-blue-500 to-purple-500 rounded-full flex items-center justify-center">
                        <MessageSquare className="w-5 h-5 text-white" />
                    </div>
                    <div>
                        <p className="font-semibold text-gray-900">
                            {feedback.customerName}
                        </p>
                        <p className="text-sm text-gray-500">
                            {feedback.user?.email}
                        </p>
                    </div>
                </div>

                <div className="flex flex-col items-end space-y-2">
                    <span
                        className={`px-3 py-1 rounded-full text-xs font-medium ${
                            feedback.approved
                                ? "bg-green-100 text-green-800"
                                : "bg-yellow-100 text-yellow-800"
                        }`}
                    >
                        {feedback.approved ? "Approved" : "Pending"}
                    </span>
                    <span
                        className={`px-2 py-1 rounded-full text-xs ${
                            feedback.feedbackType === "service"
                                ? "bg-blue-100 text-blue-800"
                                : "bg-purple-100 text-purple-800"
                        }`}
                    >
                        {feedback.feedbackType === "service"
                            ? "Service"
                            : "Book"}
                    </span>
                </div>
            </div>

            <div className="flex items-center space-x-2 mb-3">
                <div className="flex items-center space-x-1">
                    {[...Array(5)].map((_, index) => (
                        <Star
                            key={index}
                            className={`w-4 h-4 ${
                                index < feedback.rating
                                    ? "text-yellow-400 fill-current"
                                    : "text-gray-300"
                            }`}
                        />
                    ))}
                </div>
                <span className="text-sm text-gray-600">({feedback.rating}/5)</span>
            </div>

            <div className="mb-4">
                <p className="text-gray-700 leading-relaxed">
                    "{feedback.comment}"
                </p>
            </div>

            {/* Book Reference (if applicable) */}
            {feedback.book && (
                <div className="mb-4 p-3 bg-gray-50 rounded-md">
                    <p className="text-sm text-gray-600">Book Review:</p>
                    <p className="font-medium text-gray-900">
                        {feedback.book.title}
                    </p>
                    <p className="text-sm text-gray-600">
                        by {feedback.book.author}
                    </p>
                </div>
            )}

            <div className="flex justify-between items-center text-sm text-gray-500 border-t pt-3">
                <div className="flex items-center">
                    <span className="mr-1">📅</span>
                    {new Date(feedback.createdAt).toLocaleDateString("en-US", {
                        year: "numeric",
                        month: "short",
                        day: "numeric",
                        hour: "2-digit",
                        minute: "2-digit",
                    })}
                </div>

                <div className="flex space-x-2">
                    <button
                        onClick={() => onDelete(feedback)}
                        className="text-red-600 hover:text-red-900 p-1 rounded"
                        title="Delete Feedback"
                    >
                        <Trash2 className="w-4 h-4" />
                    </button>
                </div>
            </div>
        </div>
    );

    if (loading) {
        return (
            <div className="min-h-screen bg-amber-50 flex items-center justify-center">
                <div className="text-center">
                    <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-amber-600 mx-auto"></div>
                    <p className="mt-4 text-gray-600">Loading feedbacks...</p>
                </div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-amber-50">
            <div className="bg-white shadow-sm">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
                    <div className="flex items-center gap-4">
                        <h1 className="text-2xl font-bold text-gray-900">Feedback Management</h1>
                    </div>
                    <p className="text-gray-600">Manage customer feedbacks and reviews</p>
                </div>
            </div>

            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                {/* Navigation */}
                <nav className="flex space-x-8 py-4">
                    <a
                        href="/admin/books"
                        className="text-gray-500 hover:text-gray-700 px-3 py-2 rounded-md text-sm font-medium"
                    >
                        Books
                    </a>
                    <a
                        href="/admin/users"
                        className="text-gray-500 hover:text-gray-700 px-3 py-2 rounded-md text-sm font-medium"
                    >
                        Users
                    </a>
                    <a
                        href="/admin/orders"
                        className="text-gray-500 hover:text-gray-700 px-3 py-2 rounded-md text-sm font-medium"
                    >
                        Orders
                    </a>
                    <a
                        href="/admin/feedbacks"
                        className="bg-amber-600 text-white px-3 py-2 rounded-md text-sm font-medium"
                    >
                        Feedbacks
                    </a>
                </nav>

                {/* Debug Section */}
                <div className="mb-6 p-4 bg-yellow-50 border border-yellow-200 rounded-lg">
                    <div className="flex items-center gap-2 mb-2">
                        <AlertTriangle className="w-5 h-5 text-yellow-600" />
                        <h3 className="font-medium text-yellow-800">Debug Authentication</h3>
                    </div>
                    <p className="text-yellow-700 text-sm mb-3">
                        If you're experiencing authentication issues, click the debug button below to check your authentication state.
                    </p>
                    <button
                        onClick={debugAuth}
                        className="bg-yellow-600 text-white px-4 py-2 rounded text-sm hover:bg-yellow-700"
                    >
                        Debug Auth State
                    </button>
                </div>

                {/* Error Display */}
                {error && (
                    <div className="mb-6 bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded">
                        <div className="flex items-center gap-2">
                            <AlertTriangle className="w-5 h-5" />
                            <span className="font-medium">Error loading feedbacks</span>
                        </div>
                        <p className="mt-1">{error}</p>
                        <button
                            onClick={fetchAllFeedbacks}
                            className="mt-2 bg-red-600 text-white px-4 py-2 rounded text-sm hover:bg-red-700"
                        >
                            Try Again
                        </button>
                    </div>
                )}

                {/* Content */}
                <div className="bg-white rounded-xl shadow-sm p-6">
                    <div className="flex justify-between items-center mb-6">
                        <h2 className="text-xl font-semibold text-gray-900">All Feedbacks</h2>
                        <div className="text-sm text-gray-600">
                            Total: {feedbacks.length} feedbacks
                        </div>
                    </div>

                    {/* Search */}
                    <div className="mb-6">
                        <input
                            type="text"
                            placeholder="Search feedbacks..."
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-amber-500"
                        />
                    </div>

                    {/* Feedbacks List */}
                    <div className="space-y-4">
                        {currentFeedbacks.map((feedback) => (
                            <FeedbackCard
                                key={feedback.id}
                                feedback={feedback}
                                onDelete={handleDeleteClick}
                            />
                        ))}
                    </div>

                    {/* Pagination */}
                    {totalPages > 1 && (
                        <nav className="flex items-center justify-center space-x-2 mt-8">
                            <button
                                onClick={() => handlePageChange(currentPage - 1)}
                                disabled={currentPage === 1}
                                className="px-3 py-2 text-sm font-medium text-gray-500 bg-white border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
                            >
                                Previous
                            </button>
                            
                            {Array.from({ length: totalPages }, (_, i) => i + 1).map((page) => (
                                <button
                                    key={page}
                                    onClick={() => handlePageChange(page)}
                                    className={`px-3 py-2 text-sm font-medium rounded-md ${
                                        currentPage === page
                                            ? "bg-amber-600 text-white"
                                            : "text-gray-500 bg-white border border-gray-300 hover:bg-gray-50"
                                    }`}
                                >
                                    {page}
                                </button>
                            ))}
                            
                            <button
                                onClick={() => handlePageChange(currentPage + 1)}
                                disabled={currentPage === totalPages}
                                className="px-3 py-2 text-sm font-medium text-gray-500 bg-white border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
                            >
                                Next
                            </button>
                        </nav>
                    )}
                </div>
            </div>

            {/* Delete Confirmation Modal */}
            {showDeleteModal && (
                <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
                    <div className="bg-white rounded-lg p-6 max-w-md w-full mx-4">
                        <h3 className="text-lg font-medium text-gray-900 mb-4">
                            Delete Feedback
                        </h3>
                        <p className="text-gray-600 mb-6">
                            You are about to delete this feedback:
                        </p>
                        <div className="mb-6">
                            <p className="font-medium">From: {feedbackToDelete?.customerName}</p>
                            <p className="text-gray-600 mt-1">
                                "{feedbackToDelete?.comment?.substring(0, 100)}
                                {feedbackToDelete?.comment?.length > 100 ? "..." : ""}"
                            </p>
                            {feedbackToDelete?.book && (
                                <p className="text-gray-600 mt-1">
                                    Book: {feedbackToDelete.book.title}
                                </p>
                            )}
                        </div>
                        <div className="flex justify-end space-x-3">
                            <button
                                onClick={() => setShowDeleteModal(false)}
                                className="px-4 py-2 text-gray-700 bg-gray-200 rounded-md hover:bg-gray-300"
                            >
                                Cancel
                            </button>
                            <button
                                onClick={handleDeleteConfirm}
                                className="px-4 py-2 bg-red-600 text-white rounded-md hover:bg-red-700"
                            >
                                Delete
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}
