import SiteHeader from '../components/SiteHeader.jsx'
import useDocumentTitle from '../hooks/useDocumentTitle.js'

function HomePage() {
  useDocumentTitle('ShopBear')

  return (
    <>
      <SiteHeader />
      <main className="home-page" aria-label="ShopBear">
        <h1>ShopBear</h1>
      </main>
    </>
  )
}

export default HomePage
