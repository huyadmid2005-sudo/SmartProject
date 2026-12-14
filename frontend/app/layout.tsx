import type {Metadata} from 'next';
import './globals.css';
export const metadata:Metadata={title:'SmartProject | Quản lý dự án',description:'Không gian quản lý dự án doanh nghiệp'};
export default function Layout({children}:{children:React.ReactNode}){return <html lang="vi"><body>{children}</body></html>}
