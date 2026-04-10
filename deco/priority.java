package deco;

public class priority implements HealthServiceDeco
{
	HealthServiceDeco h;
	double multiplier;

	public priority(HealthServiceDeco h, double multiplier)
	{
		this.h = h;
		this.multiplier = multiplier;
	}

	@Override
	public String getDescription()
	{ // TODO Auto-generated method stub
		return h.getDescription() + "\n[Priority service premimum " + multiplier*100 +"%]  " + getCost();
	}

	@Override
	public double getCost()
	{ // TODO Auto-generated method stub
		return h.getCost()*multiplier;
	}

}
