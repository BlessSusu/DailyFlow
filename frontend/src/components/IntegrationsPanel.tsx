import { useState } from 'react';
import {
  getFeishuAuthorizeUrl,
  listJiraIssuesToday,
  saveJiraCredentials,
  sendFeishuMessage,
  subscribeReminder,
} from '../api/client';

export default function IntegrationsPanel() {
  const [jiraBase, setJiraBase] = useState('');
  const [jiraEmail, setJiraEmail] = useState('');
  const [jiraToken, setJiraToken] = useState('');
  const [jiraIssues, setJiraIssues] = useState<string[]>([]);
  const [reminderEmail, setReminderEmail] = useState('');
  const [feishuText, setFeishuText] = useState('');
  const [message, setMessage] = useState('');

  const connectJira = async () => {
    try {
      await saveJiraCredentials({ baseUrl: jiraBase, email: jiraEmail, apiToken: jiraToken });
      const issues = await listJiraIssuesToday();
      setJiraIssues(issues.map((i) => `${i.key}: ${i.summary}`));
      setMessage('Jira 已连接');
    } catch (e) {
      setMessage(e instanceof Error ? e.message : 'Jira 连接失败');
    }
  };

  const subscribe = async () => {
    try {
      await subscribeReminder({ email: reminderEmail, enabled: true, remindHour: 17, remindMinute: 30 });
      setMessage('邮件提醒已订阅（需服务端开启 SMTP）');
    } catch (e) {
      setMessage(e instanceof Error ? e.message : '订阅失败');
    }
  };

  const feishuAuth = async () => {
    try {
      const { url } = await getFeishuAuthorizeUrl();
      window.open(url, '_blank');
      setMessage('请在弹出窗口完成飞书授权');
    } catch (e) {
      setMessage(e instanceof Error ? e.message : '飞书 OAuth 未配置');
    }
  };

  const sendFeishu = async () => {
    try {
      await sendFeishuMessage(feishuText);
      setMessage('飞书消息已发送');
    } catch (e) {
      setMessage(e instanceof Error ? e.message : '发送失败');
    }
  };

  return (
    <section className="panel">
      <h2>集成与提醒</h2>
      <h3>Jira</h3>
      <div className="row">
        <input placeholder="Jira Base URL" value={jiraBase} onChange={(e) => setJiraBase(e.target.value)} />
        <input placeholder="邮箱" value={jiraEmail} onChange={(e) => setJiraEmail(e.target.value)} />
        <input type="password" placeholder="API Token" value={jiraToken} onChange={(e) => setJiraToken(e.target.value)} />
      </div>
      <button type="button" className="secondary" onClick={connectJira}>
        同步今日 Issue
      </button>
      {jiraIssues.length > 0 && (
        <ul>
          {jiraIssues.map((line) => (
            <li key={line}>{line}</li>
          ))}
        </ul>
      )}

      <h3>邮件提醒</h3>
      <div className="row">
        <input type="email" placeholder="提醒邮箱" value={reminderEmail} onChange={(e) => setReminderEmail(e.target.value)} />
        <button type="button" className="secondary" onClick={subscribe}>
          订阅 17:30 提醒
        </button>
      </div>

      <h3>飞书</h3>
      <div className="actions">
        <button type="button" className="secondary" onClick={feishuAuth}>
          飞书 OAuth
        </button>
      </div>
      <textarea placeholder="发送正文到飞书" value={feishuText} onChange={(e) => setFeishuText(e.target.value)} />
      <button type="button" className="primary" onClick={sendFeishu}>
        一键发送飞书
      </button>
      {message && <p className="meta">{message}</p>}
    </section>
  );
}
