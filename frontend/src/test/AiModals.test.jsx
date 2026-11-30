import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import AgentAssistantModal from '../components/ai/AgentAssistantModal';
import ApprovalInboxModal from '../components/ai/ApprovalInboxModal';

const mockSendAgentMessage = vi.fn();
const mockApproveAiProposal = vi.fn();
const mockRejectAiProposal = vi.fn();

vi.mock('../api/client', async () => {
  const actual = await vi.importActual('../api/client');
  return {
    ...actual,
    sendAgentMessage: (...args) => mockSendAgentMessage(...args),
    approveAiProposal: (...args) => mockApproveAiProposal(...args),
    rejectAiProposal: (...args) => mockRejectAiProposal(...args),
  };
});

describe('AI Assistant & Approval Inbox modals', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('submits agent prompt and displays tool trace and proposal action', async () => {
    mockSendAgentMessage.mockResolvedValue({
      reply: 'You have 1 overdue task. Proposed a focused Java revision task.',
      source: 'RULE',
      disclaimer: 'Generated from your saved records.',
      toolCalls: [
        { toolName: 'findOverdueTasks', summary: 'Found 1 unfinished task(s).' },
      ],
      createdProposals: [{ id: 12, title: 'Revise Spring Security' }],
    });

    render(<AgentAssistantModal open onClose={vi.fn()} />);

    const textarea = screen.getByPlaceholderText(/Ask about your overdue tasks/i);
    fireEvent.change(textarea, { target: { value: 'Check my overdue tasks' } });
    fireEvent.click(screen.getByRole('button', { name: /Ask Assistant/i }));

    await waitFor(() => {
      expect(mockSendAgentMessage).toHaveBeenCalledWith('Check my overdue tasks');
    });

    expect(
      await screen.findByText(/You have 1 overdue task\./i)
    ).toBeInTheDocument();
    expect(screen.getByText('findOverdueTasks')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Review in Approval Inbox/i })).toBeInTheDocument();
  });

  it('approves and rejects proposals from ApprovalInboxModal', async () => {
    mockApproveAiProposal.mockResolvedValue({ id: 5, status: 'APPROVED' });
    mockRejectAiProposal.mockResolvedValue({ id: 5, status: 'REJECTED' });
    const onToast = vi.fn();

    render(
      <ApprovalInboxModal
        open
        proposals={[
          {
            id: 5,
            title: 'Solve 2 sliding window problems',
            category: 'CODING_PRACTICE',
            taskDate: '2026-11-30',
            priority: 'MEDIUM',
            dataSource: 'AI',
          },
        ]}
        onClose={vi.fn()}
        onToast={onToast}
      />
    );

    fireEvent.click(screen.getByRole('button', { name: /Approve & Add Task/i }));
    await waitFor(() => {
      expect(mockApproveAiProposal).toHaveBeenCalledWith(5);
      expect(onToast).toHaveBeenCalledWith('Proposal approved and added to your tasks.', 'success');
    });

    fireEvent.click(screen.getByRole('button', { name: /^Reject$/i }));
    await waitFor(() => {
      expect(mockRejectAiProposal).toHaveBeenCalledWith(5);
      expect(onToast).toHaveBeenCalledWith('Proposal dismissed.', 'info');
    });
  });
});
