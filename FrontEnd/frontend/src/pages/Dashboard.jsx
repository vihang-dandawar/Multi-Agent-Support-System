import { useEffect, useState } from "react";
import api from "../services/api";

import {
  PieChart,
  Pie,
  Cell,
  Tooltip,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  ResponsiveContainer,
} from "recharts";

export default function Dashboard() {
  const [tickets, setTickets] = useState([]);
  const [selectedTicket, setSelectedTicket] = useState(null);
  const [logs, setLogs] = useState([]);
  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState("ALL");

  useEffect(() => {
    fetchTickets();

    const interval = setInterval(() => {
      fetchTickets();
    }, 5000);

    return () => clearInterval(interval);
  }, []);

  const fetchTickets = async () => {
    try {
      const res = await api.get("/tickets");
      setTickets(res.data);
    } catch (error) {
      console.error(error);
    }
  };

  const selectTicket = async (ticket) => {
    setSelectedTicket(ticket);

    try {
      const res = await api.get(`/tickets/${ticket.id}/logs`);
      setLogs(res.data);
    } catch (error) {
      console.error(error);
    }
  };

  const total = tickets.length;
  const resolved = tickets.filter(t => t.status === "RESOLVED").length;
  const escalated = tickets.filter(t => t.status === "ESCALATED").length;
  const open = tickets.filter(t => t.status === "OPEN").length;

  const avgConfidence =
    total === 0
      ? 0
      : (
          tickets.reduce(
            (sum, ticket) => sum + (ticket.aiConfidence || 0),
            0
          ) / total
        ).toFixed(2);

  const pieData = [
    { name: "Resolved", value: resolved },
    { name: "Escalated", value: escalated },
    { name: "Open", value: open },
  ];

  const priorityData = [
    {
      name: "HIGH",
      count: tickets.filter(t => t.priority === "HIGH").length,
    },
    {
      name: "MEDIUM",
      count: tickets.filter(t => t.priority === "MEDIUM").length,
    },
    {
      name: "LOW",
      count: tickets.filter(t => t.priority === "LOW").length,
    },
  ];

  const filteredTickets = tickets
    .filter(ticket =>
      ticket.title.toLowerCase().includes(search.toLowerCase())
    )
    .filter(
      ticket => filter === "ALL" || ticket.status === filter
    );

  return (
    <div className="flex h-screen bg-slate-100">
      {/* Sidebar */}
      <div className="w-64 bg-slate-900 text-white p-6">
        <h1 className="text-2xl font-bold mb-8">AI Support</h1>

        <div className="space-y-4 text-slate-300">
          <p>Dashboard</p>
          <p>Tickets</p>
          <p>Escalations</p>
          <p>Analytics</p>
        </div>
      </div>

      {/* Main */}
      <div className="flex-1 p-6 overflow-auto">
        {/* KPI Cards */}
        <div className="grid grid-cols-4 gap-4 mb-6">
          <Card title="Total Tickets" value={total} />
          <Card title="Resolved" value={resolved} green />
          <Card title="Escalated" value={escalated} red />
          <Card title="Avg Confidence" value={avgConfidence} />
        </div>

        {/* Charts */}
        <div className="grid grid-cols-2 gap-6 mb-6">
          {/* Pie Chart */}
          <div className="bg-white rounded-xl shadow p-4">
            <h2 className="font-bold mb-4">Ticket Status</h2>

            <ResponsiveContainer width="100%" height={300}>
              <PieChart>
                <Pie
                  data={pieData}
                  dataKey="value"
                  outerRadius={100}
                  label
                >
                  <Cell fill="#22c55e" />
                  <Cell fill="#ef4444" />
                  <Cell fill="#eab308" />
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>

          {/* Bar Chart */}
          <div className="bg-white rounded-xl shadow p-4">
            <h2 className="font-bold mb-4">Priority Breakdown</h2>

            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={priorityData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="count" fill="#3b82f6" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Main Grid */}
        <div className="grid grid-cols-3 gap-6">
          {/* Ticket Queue */}
          <div className="bg-white rounded-xl shadow p-4">
            <h2 className="font-bold text-xl mb-4">Tickets</h2>

            <input
              type="text"
              placeholder="Search tickets..."
              className="w-full border rounded-lg p-2 mb-3"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />

            <select
              className="w-full border rounded-lg p-2 mb-4"
              value={filter}
              onChange={(e) => setFilter(e.target.value)}
            >
              <option value="ALL">All</option>
              <option value="ESCALATED">Escalated</option>
              <option value="RESOLVED">Resolved</option>
              <option value="OPEN">Open</option>
            </select>

            {filteredTickets.map(ticket => (
              <div
                key={ticket.id}
                onClick={() => selectTicket(ticket)}
                className="border rounded-lg p-3 mb-3 cursor-pointer hover:bg-slate-50"
              >
                <p className="font-semibold">{ticket.title}</p>

                <span
                  className={`text-xs px-2 py-1 rounded-full ${
                    ticket.status === "ESCALATED"
                      ? "bg-red-100 text-red-700"
                      : ticket.status === "RESOLVED"
                      ? "bg-green-100 text-green-700"
                      : "bg-yellow-100 text-yellow-700"
                  }`}
                >
                  {ticket.status}
                </span>
              </div>
            ))}
          </div>

          {/* Details */}
          <div className="col-span-2 bg-white rounded-xl shadow p-6">
            {!selectedTicket ? (
              <p>Select a ticket</p>
            ) : (
              <>
                <h2 className="text-2xl font-bold mb-4">
                  {selectedTicket.title}
                </h2>

                <p><strong>Description:</strong> {selectedTicket.description}</p>
                <p><strong>Category:</strong> {selectedTicket.category}</p>
                <p><strong>Priority:</strong> {selectedTicket.priority}</p>
                <p><strong>Department:</strong> {selectedTicket.assignedDepartment}</p>

                <div className="mt-4 p-4 bg-slate-50 rounded-lg">
                  <p className="font-semibold mb-2">AI Response</p>
                  <p>{selectedTicket.aiResponse}</p>
                </div>

                <div className="mt-6">
                  <h3 className="font-bold text-lg mb-3">
                    Decision Trace
                  </h3>

                  {logs.map(log => (
                    <div
                      key={log.id}
                      className="border-l-4 border-blue-500 pl-4 mb-4"
                    >
                      <p className="font-semibold">{log.agentName}</p>
                      <p className="text-gray-600">{log.decision}</p>
                    </div>
                  ))}
                </div>
              </>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

function Card({ title, value, green, red }) {
  return (
    <div className="bg-white rounded-xl shadow p-4">
      <p className="text-gray-500">{title}</p>
      <h2
        className={`text-3xl font-bold ${
          green
            ? "text-green-600"
            : red
            ? "text-red-600"
            : ""
        }`}
      >
        {value}
      </h2>
    </div>
  );
}