export async function GET() {
  try {
    const apiUrl = process.env.AIMARKETPLACE_API_URL;

    if (!apiUrl) {
      return Response.json(
        { error: 'Backend URL is not configured.' },
        { status: 500 }
      );
    }

    const response = await fetch(`${apiUrl}/api/user/me`, {
      method: 'GET',
      cache: 'no-store',
    });

    return new Response(response.body, {
      status: response.status,
      headers: {
        'Content-Type':
          response.headers.get('content-type') ?? 'application/json',
        'Cache-Control': 'no-store',
      },
    });
  } catch {
    return Response.json(
      { error: 'Unable to connect to the Spring Boot backend.' },
      { status: 502 }
    );
  }
}